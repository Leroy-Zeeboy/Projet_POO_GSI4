// k6 Load Test - VoyageCam Reservation Concurrency
// Test: 300 achats simultanés sur 70 sièges sans double vente
// Critère: Zéro double vente, latence p95 < 500ms

import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend, Counter } from 'k6/metrics';

// Custom metrics
const doubleBookingErrors = new Counter('double_booking_errors');
const reservationLatency = new Trend('reservation_latency');
const paymentLatency = new Trend('payment_latency');
const errorRate = new Rate('errors');

// Configuration
export const options = {
  scenarios: {
    spike_test: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '30s', target: 50 },   // Ramp up
        { duration: '1m', target: 300 },   // Spike to 300 VUs
        { duration: '2m', target: 300 },   // Stay at 300
        { duration: '30s', target: 0 },    // Ramp down
      ],
      gracefulRampDown: '10s',
    },
  },
  thresholds: {
    http_req_duration: ['p(95)<500'],           // 95% of requests < 500ms
    http_req_failed: ['rate<0.01'],             // Error rate < 1%
    double_booking_errors: ['count==0'],        // ZERO double bookings
    errors: ['rate<0.01'],                      // Custom error rate < 1%
  },
};

// Base URL (API Gateway)
const BASE_URL = __ENV.API_BASE_URL || 'http://localhost:8080/api/v1';
const DEPART_ID = __ENV.DEPART_ID || 'depart-test-70-seats';
const IDEMPOTENCY_KEY_PREFIX = 'k6-load-test';

// Headers
const headers = {
  'Content-Type': 'application/json',
  'Authorization': `Bearer ${__ENV.ACCESS_TOKEN || 'mock-token'}`,
  'Idempotency-Key': '',
};

export function setup() {
  // Create a test departure with 70 seats
  // In real scenario, this would be done via API or test data setup
  console.log('Setting up test departure with 70 seats...');
  return { departId: DEPART_ID };
}

export default function (data) {
  const vu = __VU;
  const iter = __ITER;
  const seatNumber = (vu % 70) + 1; // Distribute across 70 seats

  // Unique idempotency key per VU per iteration
  headers['Idempotency-Key'] = `${IDEMPOTENCY_KEY_PREFIX}-${vu}-${iter}`;

  // 1. Search available seats (lightweight)
  const searchStart = new Date();
  const searchRes = http.get(`${BASE_URL}/departs/${data.departId}/sieges?classe=CLASSIQUE`, { headers });
  const searchDuration = new Date() - searchStart;

  check(searchRes, {
    'search status 200': (r) => r.status === 200,
    'search has seats': (r) => r.json().length > 0,
  }) || errorRate.add(1);

  // 2. Select a seat (block for 10 min)
  const seatPayload = JSON.stringify({
    siegeNumero: seatNumber,
  });

  const blockStart = new Date();
  const blockRes = http.post(`${BASE_URL}/reservations/${data.departId}/bloquer-siege`, seatPayload, { headers });
  const blockDuration = new Date() - blockStart;

  const blockSuccess = check(blockRes, {
    'block status 200 or 409': (r) => r.status === 200 || r.status === 409,
  });

  if (!blockSuccess) {
    errorRate.add(1);
    return;
  }

  if (blockRes.status === 409) {
    // Seat already blocked - this is expected under high concurrency
    // But we track double bookings separately
    const body = blockRes.json();
    if (body.code === 'SIEGE_DEJA_BLOQUE') {
      doubleBookingErrors.add(1);
    }
    return;
  }

  // 3. Create reservation (passenger info)
  const reservationPayload = JSON.stringify({
    departId: data.departId,
    siegeId: blockRes.json().siegeId,
    passager: {
      nom: `User${vu}`,
      prenom: `Test${iter}`,
      email: `user${vu}@test.com`,
      telephone: `6${String(vu).padStart(8, '0')}`,
      cni: `CNI${String(vu).padStart(9, '0')}`,
      dateNaissance: '1990-01-01',
      contactUrgenceNom: 'Contact Urgence',
      contactUrgenceTelephone: '690000000',
    },
    idempotencyKey: headers['Idempotency-Key'],
  });

  const reservationStart = new Date();
  const reservationRes = http.post(`${BASE_URL}/reservations`, reservationPayload, { headers });
  const reservationDuration = new Date() - reservationStart;

  reservationLatency.add(reservationDuration);

  const reservationSuccess = check(reservationRes, {
    'reservation status 201': (r) => r.status === 201,
    'reservation has id': (r) => !!r.json().id,
  }) || errorRate.add(1);

  if (!reservationSuccess) return;

  const reservationId = reservationRes.json().id;

  // 4. Initiate payment (Mobile Money simulation)
  const paymentPayload = JSON.stringify({
    reservationId,
    montant: 15000,
    mode: 'MTN_MOMO',
    telephone: `6${String(vu).padStart(8, '0')}`,
    idempotencyKey: headers['Idempotency-Key'],
  });

  const paymentStart = new Date();
  const paymentRes = http.post(`${BASE_URL}/paiements`, paymentPayload, { headers });
  const paymentDuration = new Date() - paymentStart;

  paymentLatency.add(paymentDuration);

  check(paymentRes, {
    'payment status 201': (r) => r.status === 201,
    'payment initiated': (r) => r.json().statut === 'INITIE' || r.json().statut === 'REUSSI',
  }) || errorRate.add(1);

  // Small sleep to simulate user think time
  sleep(Math.random() * 2 + 0.5);
}

export function teardown(data) {
  console.log('Load test completed');
  console.log('Check results for double booking errors (should be 0)');
}