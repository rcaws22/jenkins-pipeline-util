def call(ENV, STACK, REGIONS, PRODUCT, ROLE) {
    def pkg = readJSON file: 'package.json'
    def pkgName = pkg.name?.trim()
    def pkgVersion = pkg.version?.trim()
    def job = 'GCPCD/gcpdev-cd/master'

    def handle = triggerRemoteJob job: job,
        enhancedLogging: true,
        shouldNotFailBuild: true,
        overrideTrustAllCertificates: true,
        remoteJenkinsName: 'RemoteServerGCPOSS',
        trustAllCertificates: true,
        useCrumbCache: true,
        useJobInfoCache: true,
        parameters: [
            "ENVIRONMENT=$ENV",
            "STACK_NAME=$STACK",
            "PRODUCT=$PRODUCT",
            "ROLE=$ROLE",
            "ARTIFACT_NAME=$pkgName",
            "VERSION=$pkgVersion",
            "REGIONS=$REGIONS"
        ].join('\n'),
        auth: CredentialsAuth(credentials: 'remotesecretgcposs')
    echo "Remote tests status: ${handle.buildStatus.toString()}"
}
