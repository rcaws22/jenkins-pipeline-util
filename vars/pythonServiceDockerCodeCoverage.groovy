//function name : pythonServiceDockerCodeCoverage
/*
 * Executes a code coverage inside the docker image which gets built using Dockerfile_pytest_coverage
 * and copies the coverage.xml report to local workspace
 */
def call(args) {
    def script = args.script
    assert(script)

    sh "/bin/init.sh"
    sh "cp /app/coverage.xml ./"

}
