def call() {
  def pkg = readJSON file: 'package.json'
  pkg.version
}