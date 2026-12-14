FROM jenkins/jenkins:lts-jdk21

USER root

# Build and deploy tools the Jenkinsfile calls: mvn, docker (CLI only), ansible-playbook, ssh-agent.
RUN apt-get update \
    && apt-get install -y --no-install-recommends maven docker-cli ansible openssh-client curl \
    && rm -rf /var/lib/apt/lists/*

# Give the jenkins user access to the host's Docker socket, whose group ID differs per machine.
ARG DOCKER_GID=0
RUN if ! getent group "${DOCKER_GID}" >/dev/null; then groupadd -g "${DOCKER_GID}" hostdocker; fi \
    && usermod -aG "$(getent group "${DOCKER_GID}" | cut -d: -f1)" jenkins

USER jenkins
