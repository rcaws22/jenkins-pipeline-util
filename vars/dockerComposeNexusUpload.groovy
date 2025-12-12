/*
 * Deploys a docker-compose.yaml file to Nexus
 * @param Map args options
 * @param Object args.script the running jenkins pipeline script
 * @param string [args.repoOrg] the github organization
 * @param string [args.repoName] the github repository name
 * @param string [args.releaseVersion] the github repository release tag
 * @returns {Object} an object with downloadUrl property
 *
 * The following conventions/assumptions MUST hold:
 *  The nexus base url is defined in the NEXUS_BASE_URL env var.
 *  docker-compose.yaml exists in the root of the workspace.
 */
 def call(args) {
  def script = args.script
  assert(script)

  def startTime = System.currentTimeMillis()

  def repoOrg = args.repoOrg
  def repoName = args.repoName
  def releaseVersion = args.releaseVersion

  def dockerComposeFile = "docker-compose.yml"
  def nexusBaseUrl = script.env.NEXUS_BASE_URL

  assert repoOrg
  assert repoName
  assert releaseVersion
  assert nexusBaseUrl

  if (!fileExists(dockerComposeFile)) {
    error("${dockerComposeFile} file required")
  }

  def u = new URL(nexusBaseUrl)
  def portStr = (u.port == -1 ? '' : ":${u.port}")
  def uploadBaseUrl = "${u.protocol}://${u.host}${portStr}/nexus"

  def uploadUrl = "$uploadBaseUrl/repository/packages/docker-compose/$repoOrg/$repoName/$releaseVersion/$dockerComposeFile"

  echo "Uploading $dockerComposeFile to $uploadUrl"

  withCredentials([usernamePassword(credentialsId: 'nexus_upload',
    usernameVariable: 'USERNAME', passwordVariable: 'PASSWORD')]) {
    sh """NO_PROXY=* curl -v -u '$USERNAME:$PASSWORD' \\
      --upload-file $dockerComposeFile \\
      '$uploadUrl'
    """
  }

  def duration = System.currentTimeMillis() - startTime
  echo "Uploaded $uploadUrl (${duration}ms)"
  [downloadUrl: uploadUrl]
}
