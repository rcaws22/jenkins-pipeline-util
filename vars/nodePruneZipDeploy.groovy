/*
 * Prunes non-production dependencies, runs the zip script,
 *   and deploys the zip to nexus.
 * @param Map args options
 * @param Object args.script the running jenkins pipeline script
 * @param boolean [args.versionWithTimestamp=false] when true, sets the artifact
 *   version to the current date/time stamp. Otherwise, the package.json version is used.
 */
def call(args) {
  def script = args.script
  assert script

  def pkg = readJSON file: 'package.json'
  def pkgName = pkg.name?.trim()
  assert pkgName

  def pkgSuffix = script.env.PACKAGE_SUFFIX

  def zipper
  try {
    zipper = pkg.scripts.zip
  } catch (Exception ex) {
    error('expected package.json to contain scripts.zip')
  }
  sshagent(['Rl9_ssh_key']) {
    sh 'npm prune --production'
  }
  if (pkgSuffix) {
    sh "export PACKAGE_SUFFIX=${pkgSuffix}"
  }
  sh 'npm run zip'

  nodeNexusDeploy(args)
}
