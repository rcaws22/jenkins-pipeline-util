//function name : sonarScan
/*
 * Executes a Sonar scan within the docker build container
 */
def call(args) {
  def script = args.script
  assert(script)

  def sonarQubeEnv = 'SonarServer_' + getWorkerDc()
  withSonarQubeEnv(sonarQubeEnv) {
    sh 'set -x'

    sh 'export WORKDIR=/app'

    // Run sonar-scanner
    sh 'sonar-scanner'
  }
}
