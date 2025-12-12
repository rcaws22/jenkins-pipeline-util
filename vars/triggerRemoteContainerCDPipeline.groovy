def call(ENV, STACK, REGIONS, REPO_ORG, REPO, REPO_TAG) {
    def job = 'GCPCD/deploy-container'

    def handle = triggerRemoteJob job: job,
        enhancedLogging: true,
        shouldNotFailBuild: true,
        overrideTrustAllCertificates: true,
        remoteJenkinsName: 'RemoteServerGCPOSS',
        trustAllCertificates: true,
        useCrumbCache: true,
        useJobInfoCache: true,
        parameters: [
            "CONTAINER_ORG_NAME=$REPO_ORG",
            "CONTAINER_REPO_TAG=$REPO_TAG",
            "CONTAINER_REPO=$REPO",
            "ENVIRONMENT=$ENV",
            "REGIONS=$REGIONS",
            "STACK_NAME=$STACK"
        ].join('\n'),
        auth: CredentialsAuth(credentials: 'remotesecretgcposs')
    echo "Remote tests status: ${handle.buildStatus.toString()}"
}
