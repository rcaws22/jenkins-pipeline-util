/*
 * Perform standard setup tasks for a node.js build
 * @param Map args options
 * @param Object args.script the running jenkins pipeline script
 */
def call(args) {
  def script = args.script
  assert(script)

  if (!fileExists('package.json')) {
    error('package.json required')
  }
  
  def pkg = readJSON file: 'package.json'
  def pkgScripts = pkg.scripts

  /*
   * zip and curl are required for deployment.
   * g++ is required to compile native addons.
   * If any are absent, which exits with a non-zero exit code ($?),
   *   and the build will fail fast-ish.
   */
  sh 'which g++'
  sh 'which curl'
  sh 'which zip'

  cleanWorkspace()

  npmInstall()

  if (pkgScripts && pkgScripts.dist) {
    sh 'npm run dist'
  }
}
