/*
 * Deploys a zip file to nexus
 * @param Map args options
 * @param Object args.script the running jenkins pipeline script
 * @param boolean [args.versionWithTimestamp=false] when true, sets the artifact
 *   version to the current date/time stamp.
 * @param boolean [args.versionWithBuildNumber=false] when true, sets the artifact
 *   version to the BUILD_NUMBER environment variable.
 * If neither versionWithTimestamp nor versionWithBuildNumber is true,
 *   the package.json version is used.
 * @param string [args.repository=releases] the nexus repository
 * @param string [args.groupId=package.json name] the maven groupId
 * @param string [args.artifactId=package.json name] the maven artifactId
 * @param string [args.useMaven=false] Use mvn command instead of curl. Usage of
 *   Maven is necessary for snapshot repositories but it works for others too.
 * @returns {Object} an object with downloadUrl and pkgVersion properties
 *
 * The following conventions/assumptions MUST hold:
 *  The nexus base url is defined in the NEXUS_BASE_URL env var.
 *  package.json exists in the root of the workspace.
 *  package.json name prop is used for the groupId and artifactId unless the corresponding arguments are specified
 *  The zip to be deployed exists, and the basename is the same as the package.json name prop
 * For Maven command to work the JAVA_HOME must be set correctly. Set JAVA_HOME
 *  environment variable in build pipeline with correct value
 */
def call(args) {
  def script = args.script
  assert(script)

  def dc = getWorkerDc()

  def startTime = System.currentTimeMillis()
  def pkg = readJSON file: 'package.json'
  def pkgName = pkg.name?.trim()
  def pkgSuffix = script.env.PACKAGE_SUFFIX

  if (pkgSuffix) {
    pkgName = "${pkgName}${pkgSuffix}"
  }

  def pkgVersion = pkg.version?.trim()

  if (args.versionWithTimestamp && args.versionWithBuildNumber) {
    error('versionWithTimestamp and versionWithBuildNumber are mutually exclusive')
  }

  if (args.versionWithTimestamp) {
    def now = new Date()
    pkgVersion = now.format("YYYYMMdd'T'HHmm")
  } else if (args.versionWithBuildNumber) {
    pkgVersion = script.env.BUILD_NUMBER
  }

  def zipFile = "${pkgName}.zip"
  def nexusBaseUrl = script.env.NEXUS_BASE_URL

  assert pkgName
  assert pkgVersion
  assert nexusBaseUrl

  if (!fileExists(zipFile)) {
    error("zip file ${zipFile} required")
  }

  def repository = dc == 'gcp' ? 'greleases' : 'releases'
  if (args.repository) {
    repository = args.repository
  }

  def groupId = pkgName
  if (args.groupId) {
    groupId = args.groupId
  }

  def artifactId = pkgName
  if (args.artifactId) {
    artifactId = args.artifactId
  }

  def u = new URL(nexusBaseUrl)
  def portStr = (u.port == -1 ? '' : ":${u.port}")
  def uploadBaseUrl = "${u.protocol}://${u.host}${portStr}/nexus"

  def useMaven = args.useMaven
  if (useMaven) {
    def uploadUrl = dc == 'gcp' ? "$uploadBaseUrl/repository/$repository/" : "$uploadBaseUrl/content/repositories/$repository/"

    echo "Uploading $pkgName@$pkgVersion to $uploadUrl"

    def configFileId = 'mavenpublish_' + getWorkerDc()
    configFileProvider([configFile(fileId: configFileId, variable: 'MAVEN_SETTINGS')]) {
      sh """
        mvn -B deploy:deploy-file \\
          -s $MAVEN_SETTINGS \\
          -Durl=$uploadUrl \\
          -DrepositoryId=nexus \\
          -DgroupId=$groupId \\
          -DartifactId=$artifactId \\
          -Dversion=$pkgVersion \\
          -Dpackaging=zip \\
          -Dfile=$zipFile \\
          -DgeneratePom=true \\
          -e -ff
      """
    }
  } else {
    def uploadUrl = "$uploadBaseUrl/service/rest/v1/components?repository=$repository"

    echo "Uploading $pkgName@$pkgVersion to $uploadUrl"

    withCredentials([usernamePassword(credentialsId: 'nexus_upload',
      usernameVariable: 'USERNAME', passwordVariable: 'PASSWORD')]) {
      sh """NO_PROXY=* curl -v -fsSL -u '$USERNAME:$PASSWORD' \\
        --connect-timeout 5 \\
        -F 'maven2.generate-pom=true' \\
        -F 'maven2.groupId=$groupId' \\
        -F 'maven2.artifactId=$artifactId' \\
        -F 'maven2.packaging=zip' \\
        -F 'version=$pkgVersion' \\
        -F 'maven2.asset1=@$zipFile;type=application/zip' \\
        -F 'maven2.asset1.extension=zip' \\
        '$uploadUrl'
      """
    }
  }

  def duration = System.currentTimeMillis() - startTime

  def downloadUrl = "$uploadBaseUrl/repository/$repository/$groupId/$artifactId/$pkgVersion/${pkgName}-${pkgVersion}.zip"
  echo "Uploaded $downloadUrl (${duration}ms)"
  [downloadUrl: downloadUrl, pkgVersion: pkgVersion]
}
