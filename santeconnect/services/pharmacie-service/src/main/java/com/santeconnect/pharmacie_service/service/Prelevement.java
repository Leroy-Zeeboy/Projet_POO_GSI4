package com.santeconnect.pharmacie_service.service;

import com.santeconnect.pharmacie_service.entity.Lot;

public record Prelevement(Lot lot, int quantite) { }