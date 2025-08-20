# Use official Gradle with JDK 21
FROM gradle:8.9-jdk21 AS dev

# Set working directory inside container
WORKDIR /app/backend

# Copy build scripts first (better caching)
COPY backend/build.gradle* backend/settings.gradle* ./
COPY backend/gradle ./gradle

# Pre-fetch dependencies (so builds are faster later)
RUN gradle --no-daemon dependencies || true

# Copy source code
COPY backend ./

# Expose backend ports
EXPOSE 8080 5005

# Run with live reload
CMD ["gradle","bootRun","--continuous","--no-daemon"]
