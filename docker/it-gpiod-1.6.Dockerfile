FROM eclipse-temurin:25-jdk-jammy

# runtime library only (pulled in by gpiod), JGPIO must not need libgpiod-dev
RUN apt-get update \
 && apt-get install -y --no-install-recommends \
      ca-certificates gpiod \
 && gpiodetect --version | grep '1\.6' \
 && ldconfig -p | grep 'libgpiod\.so\.2' \
 && rm -rf /var/lib/apt/lists/*
