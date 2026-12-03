FROM eclipse-temurin:25-jdk

# runtime library only (pulled in by gpiod), JGPIO must not need libgpiod-dev
RUN apt-get update \
 && apt-get install -y --no-install-recommends \
      ca-certificates gpiod \
 && gpiodetect --version | grep -E '2\.' \
 && ldconfig -p | grep 'libgpiod\.so\.3' \
 && rm -rf /var/lib/apt/lists/*
