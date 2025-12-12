/*
 * Fire and forget the CD pipeline
 */
def call(ENV, STACK, REGIONS) {
    def pkg = readJSON file: 'package.json'
    def pkgName = pkg.name?.trim()
    def pkgVersion = pkg.version?.trim()
    
    build job: '../../GCPCD/gcpdev-cd/master',
        parameters: [
            string(name: 'ARTIFACT_NAME', value: pkgName),
            string(name: 'VERSION', value: pkgVersion),
            string(name: 'ENVIRONMENT', value: ENV),
            string(name: 'STACK_NAME', value: STACK),
            string(name: 'REGIONS', value: REGIONS)
        ],
        wait: false
}
