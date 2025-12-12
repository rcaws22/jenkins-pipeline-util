/*
 * Prunes non-production dependencies, runs docker build
 *   tags, and pushes the image to the 247docker registry
 *   (https://nexus.cicd.sv2.247-inc.net/nexus/#browse/browse:247docker).
 *
 * The name of the image is derived from the name and version properties
 *   in the app's package.json. The version MUST be updated as part of the PR.
 *   The build should fail if an image with that name:version
 *   already exists in the registry since nexus should NOT allow redeployment of images.
 *   If non-empty PKG_NAME_OVERRIDE value is included in the args, it will be used
 *   instead of the name property from package.json.
 *
 * @param Map args options
 * @param Object args.script the running jenkins pipeline script
 */
def call(args) {
  def script = args.script
  assert script

  def dockerAPIBaseUrl = script.env.DOCKER_REGISTRY_URL
  assert dockerAPIBaseUrl

  def startTime = System.currentTimeMillis()

  def pkg = readJSON file: 'package.json'
  def pkgNameOverride = script.env.PKG_NAME_OVERRIDE?.trim()
  def pkgName = pkgNameOverride ? pkgNameOverride : pkg.name?.trim()
  def pkgVersion = pkg.version?.trim()

  def u = new URL(dockerAPIBaseUrl)
  def portStr = (u.port == -1 ? '' : ":${u.port}")
  def dockerRegBaseUrl = "${u.protocol}://${u.host}${portStr}"

  if (!script.env.SKIP_NPM_PRUNE_PRODUCTION) {
    sshagent(['Rl9_ssh_key']) { 
      sh 'npm prune --production'
    }
  }

  // withRegistry credentials argument ('247docker') is useless when running build inside container
  //   maybe due to https://issues.jenkins-ci.org/browse/JENKINS-44249
  // As a workaround we mount jenkins homedir when running the container (see -v above)
  //   and count on the homedir to contain auths in .docker/config.json
  docker.withRegistry(dockerRegBaseUrl) {
    sh 'set | sort'
    // The order of parameters in docker.build() call must match that of 'docker build' command line.
    def customImage = docker.build("${pkgName}:${pkgVersion}", "--pull .")
    customImage.push()
  }

  def duration = System.currentTimeMillis() - startTime

  echo "Pushed ${u.host}${portStr}:$pkgName/$pkgVersion (${duration}ms)"
}
