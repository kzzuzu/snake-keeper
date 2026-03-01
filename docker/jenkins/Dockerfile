# Jenkins with pre-installed tools for Snake Keeper CI/CD
FROM jenkins/jenkins:lts-jdk21

# Switch to root to install additional tools
USER root

# Install Maven
ARG MAVEN_VERSION=3.9.6
RUN curl -fsSL https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz | tar xzf - -C /opt \
    && ln -s /opt/apache-maven-${MAVEN_VERSION} /opt/maven \
    && ln -s /opt/maven/bin/mvn /usr/local/bin/mvn

# Install Node.js and npm
ARG NODE_VERSION=20
RUN curl -fsSL https://deb.nodesource.com/setup_${NODE_VERSION}.x | bash - \
    && apt-get install -y nodejs \
    && npm install -g npm@latest

# Install Docker CLI (for Docker-in-Docker if needed)
RUN apt-get update && apt-get install -y \
    apt-transport-https \
    ca-certificates \
    curl \
    gnupg \
    lsb-release \
    && curl -fsSL https://download.docker.com/linux/debian/gpg | gpg --dearmor -o /usr/share/keyrings/docker-archive-keyring.gpg \
    && echo "deb [arch=$(dpkg --print-architecture) signed-by=/usr/share/keyrings/docker-archive-keyring.gpg] https://download.docker.com/linux/debian $(lsb_release -cs) stable" | tee /etc/apt/sources.list.d/docker.list > /dev/null \
    && apt-get update \
    && apt-get install -y docker-ce-cli \
    && apt-get clean \
    && rm -rf /var/lib/apt/lists/*

# Set environment variables
ENV MAVEN_HOME=/opt/maven
ENV JAVA_HOME=/opt/java/openjdk
ENV PATH="${MAVEN_HOME}/bin:${PATH}"

# Verify installations
RUN echo "=== Tool Versions ===" \
    && java -version \
    && mvn -version \
    && node -v \
    && npm -v \
    && docker --version

# Disable security for local development (no login required)
COPY docker/jenkins/init/disable-security.groovy /usr/share/jenkins/ref/init.groovy.d/disable-security.groovy

# Switch back to jenkins user
USER jenkins

# Skip initial setup wizard (optional)
# ENV JAVA_OPTS="-Djenkins.install.runSetupWizard=false"

# Pre-install recommended plugins
RUN jenkins-plugin-cli --plugins \
    git \
    workflow-aggregator \
    docker-workflow \
    junit \
    jacoco \
    credentials-binding \
    ssh-agent

# Expose Jenkins port
EXPOSE 8080 50000
