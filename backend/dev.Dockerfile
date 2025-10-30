# Use official Gradle with JDK 21
FROM gradle:8.9-jdk21 AS dev

# Set working directory inside container
WORKDIR /app/backend

# Expose backend ports
EXPOSE 8080 5005

# Start two processes:
# 1) Gradle continuous compiler that rebuilds classes on changes
# 2) bootRun to launch the app; Spring DevTools will restart on classpath changes
CMD ["/bin/sh","-lc", "\
  ./gradlew -t classes --no-daemon & \
  exec ./gradlew bootRun --no-daemon \
"]

# to run test suite once before launching the app
#CMD ["/bin/sh","-lc", "\
#  ./gradlew clean test --no-daemon || echo 'Tests failed, continuing anyway...' ; \
#  ./gradlew -t classes --no-daemon & \
#  exec ./gradlew bootRun --no-daemon \
#"]
