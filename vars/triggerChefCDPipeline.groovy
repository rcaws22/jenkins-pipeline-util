/*
 * Fire and forget the ChefCD pipeline
 */
def call(REPO_NAME, RESOURCE_NAMES, ENV, STACK, REGIONS) {
    build job: '../../chef/CD-CHEF-COOKBOOK',
        parameters: [
            string(name: 'ORGANIZATION_NAME', value: '247cd'),
            string(name: 'REPO_NAME', value: REPO_NAME),
            string(name: 'GIT_BRANCH', value: 'master'),
            string(name: 'RESOURCES', value: 'cookbooks'),
            string(name: 'SUB_DIRECTORY', value: 'Not Applicable'),
            string(name: 'RESOURCE_NAMES', value: RESOURCE_NAMES),
            string(name: 'ENVIRONMENT', value: ENV),
            string(name: 'STACK_NAME', value: STACK),
            string(name: 'REGIONS', value: REGIONS)
        ],
        wait: true
}
