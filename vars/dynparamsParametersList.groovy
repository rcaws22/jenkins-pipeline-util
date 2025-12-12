/*
 * Copyright 2020 Google LLC. This software is provided as-is, without warranty or 
 * representation for any use or purpose. Your use of it is subject to your 
 * agreement with Google.
 */


def call() {
  return [
        [$class: 'ChoiceParameter', 
            choiceType: 'PT_SINGLE_SELECT', 
            description: 'Select the Environment Name from the Dropdown List', 
            filterable: true, 
            name: 'ENVIRONMENT', 
            randomName: 'choice-parameter-1265303067252994',
            script: [
                $class: 'GroovyScript', 
                script: [
                    sandbox: true, 
                    script: dynparams.getEnvironmentScript(),
                ],
                fallbackScript: [
                    sandbox: true, 
                    script: 'return["Could not get list of environments"]'
                ], 
            ]
        ],
        [$class: 'CascadeChoiceParameter', 
            choiceType: 'PT_SINGLE_SELECT', 
            description: 'Select the Stack Name from the Dropdown List', 
            filterable: true, 
            name: 'STACK_NAME', 
            referencedParameters: 'ENVIRONMENT',
            randomName: 'choice-parameter-1265303067252995',
            script: [
                $class: 'GroovyScript', 
                script: [
                    sandbox: true, 
                    script: dynparams.getStackScript(),
                ],
                fallbackScript: [
                    sandbox: true, 
                    script: 'return["Could not get list of stacks"]'
                ], 
            ]
        ], 
        [$class: 'CascadeChoiceParameter', 
            choiceType: 'PT_SINGLE_SELECT',
            description: 'Select the Product from the dropdown list',
            name: 'PRODUCT', 
            referencedParameters: 'ENVIRONMENT,STACK_NAME',
            randomName: 'choice-parameter-1265303067252993',
            script: [
                $class: 'GroovyScript', 
                script: [
                    sandbox: true, 
                    script: dynparams.getProductScript(),
                ],
                fallbackScript: [
                    sandbox: true, 
                    script: 'return ["Could not get list of products"]',
                ], 
            ]
        ],
        [$class: 'CascadeChoiceParameter', 
            choiceType: 'PT_SINGLE_SELECT', 
            description: 'Select the Component to be deployed from the dropdown list', 
            filterable: true, 
            name: 'ROLE', 
            referencedParameters: 'ENVIRONMENT,STACK_NAME,PRODUCT',
            randomName: 'choice-parameter-1265303067252996',
            script: [
                $class: 'GroovyScript', 
                script: [
                    sandbox: true, 
                    script: dynparams.getComponentScript(),
                ],
                fallbackScript: [
                    sandbox: true, 
                    script: 'return["Could not get list of components"]'
                ], 
            ]
        ], 
        [$class: 'CascadeChoiceParameter', 
            choiceType: 'PT_SINGLE_SELECT', 
            description: 'Select the Artifact to be deployed from the dropdown list', 
            filterable: true, 
            name: 'ARTIFACT_NAME', 
            referencedParameters: 'ENVIRONMENT,STACK_NAME,ROLE',
            randomName: 'choice-parameter-1265303067252997',
            script: [
                $class: 'GroovyScript', 
                script: [
                    sandbox: true,
                    script: dynparams.getArtifactScript(),
                ],
                fallbackScript: [
                    sandbox: true, 
                    script: 'return["Could not get list of artifacts"]'
                ], 
            ]
        ], 
        [$class: 'StringParameterDefinition', defaultValue: '0.0.1', description: 'Version of artifact to deploy', name: 'VERSION'],

        [$class: 'CascadeChoiceParameter', 
            choiceType: 'PT_CHECKBOX',
            description: 'Select the region(s) where to deploy the artifact',
            name: 'REGIONS', 
            referencedParameters: 'ENVIRONMENT,STACK_NAME,ROLE',
            randomName: 'choice-parameter-1265303067252998',
            script: [
                $class: 'GroovyScript', 
                script: [
                    sandbox: true, 
                    script: dynparams.getRegionScript(),
                ],
                fallbackScript: [
                    sandbox: true, 
                    script: 'return ["Could not get list of regions"]',
                ], 
            ]
        ] 
    ]
}

