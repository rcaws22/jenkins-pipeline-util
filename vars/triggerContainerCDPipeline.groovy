/*
 * Fire and forget the Container CD pipeline
 */
def call(ENV, STACK, REGIONS, REPO_ORG, REPO, REPO_TAG) {
    build job: 'GCPCD/deploy-container',
        parameters: [
            string(name: 'CONTAINER_ORG_NAME', value: REPO_ORG),
            string(name: 'CONTAINER_REPO_TAG', value: REPO_TAG),
            string(name: 'CONTAINER_REPO', value: REPO),
            string(name: 'ENVIRONMENT', value: ENV),
            string(name: 'STACK_NAME', value: STACK),
            string(name: 'REGIONS', value: REGIONS)
        ],
        wait: false
}
