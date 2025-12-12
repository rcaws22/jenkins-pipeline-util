/**
 * Publishes an npm module to internal npm registry
 *
 * @param Map args options
 * @param Object args.script the running jenkins pipeline script
 * @param boolean [args.tag=latest] When a tag is set it publishes a non-stable
 *   release. This tag can be referred to install this npm module using
 *   npm install <package-name>@<tag>
 *   See https://docs.npmjs.com/cli/v7/commands/npm-dist-tag
 * @param boolean [args.versionSuffix=<commit_sha>-<tag>] When provided this
 *   overrides the default version suffix generation mechanism for non-stable
 *   releases. Note that the setting is only applied when tag is not latest
 *   Default package created - <package_version>-<commit_sha>-<tag>
 *     Example - 1.2.1-cf41d8e-alpha
 *   Using this override - <package_version>-<versionSuffix>
 *     Example - 1.2.1-rc1
 *
 * The following conventions/assumptions MUST hold:
 *  package.json exists in the root of the workspace.
 *  package.json name prop starts with @tfs/
 *  module is deployed to internal npm registry
 *  module version does not exist in the registry
 */

def call(args) {
  def pkg = readJSON file: 'package.json'
  assert pkg.name ==~ ~/^@tfs\/[a-z0-9-]+/
  assert pkg.publishConfig.registry
  assert args.script

  def tag = 'latest'
  if (args.tag) {
    tag = args.tag
  }

  def isUnstable = tag != 'latest'

  def versionSuffix
  if (args.versionSuffix) {
    versionSuffix = args.versionSuffix
  } else {
    def commit = sh (
      script: 'git rev-parse --short HEAD',
      returnStdout: true
    ).trim()
    versionSuffix = "$commit-$tag"
  }

  if (isUnstable) {
    def pkgVersion = pkg.version
    def packageVersion = "$pkgVersion-$versionSuffix"
    sh "npm version $packageVersion --commit-hooks=false --git-tag-version=false"
  }

  def npmrcConfig = 'npmpublish_' + getWorkerDc()
  withNPM(npmrcConfig: npmrcConfig) {
    sh "npm publish --tag $tag"
  }
}
