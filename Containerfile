FROM docker.io/library/gradle:9.6.0-jdk17

USER root

ARG CMDLINE_TOOLS_REVISION=15859902
ARG CMDLINE_TOOLS_SHA256=4e4c464f145a7512b57d088ac6c278c03c9eea610886b35a5e0804e74eedf583

ENV ANDROID_HOME=/opt/android-sdk
ENV ANDROID_SDK_ROOT=/opt/android-sdk
ENV ANDROID_TOOLS_ROOT=/opt/android-tools

ENV PATH="${ANDROID_TOOLS_ROOT}/cmdline-tools/latest/bin:${ANDROID_HOME}/platform-tools:${PATH}"

RUN apt-get update && \
	apt-get install -y --no-install-recommends \
	ca-certificates \
	curl \
	unzip && \
	rm -rf /var/lib/apt/lists/*

RUN set -eux; \
	mkdir -p "${ANDROID_TOOLS_ROOT}/cmdline-tools"; \
	curl -fL \
	"https://dl.google.com/android/repository/commandlinetools-linux-${CMDLINE_TOOLS_REVISION}_latest.zip" \
	-o /tmp/android-tools.zip; \
	echo "${CMDLINE_TOOLS_SHA256}  /tmp/android-tools.zip" | sha256sum -c -; \
	unzip -q /tmp/android-tools.zip -d /tmp/android-tools; \
	mv /tmp/android-tools/cmdline-tools \
	"${ANDROID_TOOLS_ROOT}/cmdline-tools/latest"; \
	rm -rf /tmp/android-tools /tmp/android-tools.zip

WORKDIR /workspace

CMD ["bash"]
