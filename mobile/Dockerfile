# VoyageCam Mobile - Dockerfile for CI/CD
# Used for building and testing in pipeline
# Actual mobile distribution uses Flutter build commands directly

FROM cirrusci/flutter:3.24 AS builder

WORKDIR /app

# Install dependencies
COPY pubspec.yaml pubspec.lock ./
RUN flutter pub get

# Copy source
COPY . .

# Run tests
RUN flutter test --coverage

# Build for different platforms (as needed in CI)
# RUN flutter build apk --release
# RUN flutter build ios --release --no-codesign
# RUN flutter build web --release

# Production stage (for web build artifact)
FROM nginx:alpine AS web-runner

COPY --from=builder /app/build/web /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]