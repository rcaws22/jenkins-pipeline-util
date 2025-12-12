/*
 * Copyright 2020 Google LLC. This software is provided as-is, without warranty or 
 * representation for any use or purpose. Your use of it is subject to your 
 * agreement with Google.
 */

String getEnvironmentScript() {
  envs = ['']
  envs += getEnvironments()
  //print "getEnvironments: " + envs + "\n"
  quoted_list = buildQuotedListFromList(envs.sort())
  return "return $quoted_list"
}

/*
 * This function is run once when the parameters page is loaded for the first time
 */
String getStackScript() {
  mdata = metadata()
  metadata_map = buildQuotedHashMap(mdata['fulltree'])

  /*
   * This script is run when the ENVIRONMENT parameter is changed. It appears to 
   * be done via AJAX, so the whole page is *not* reloaded. This affects which 
   * functions we can safely call.
   */
return """
  try {
    mdata = $metadata_map
    stack_list = ['']
    if (ENVIRONMENT == '') {
      stack_list = ['<Environment blank>']
    } else {
      for (e in mdata[ENVIRONMENT]) {
        stack_list += e.key
      }
    }
    return stack_list.sort()
  } catch(Exception ex) {
    return ['Stack failed to load - ' + ex.toString()]
  }
"""
}

String getProductScript() {
  mdata = metadata()
  product_map = buildQuotedHashMap(mdata['productmap'])
  metadata_map = buildQuotedHashMap(mdata['fulltree'])

  /*
   * This script is run when other parameters are changed. Limit which products 
   * are displayed depending on the environment and stack. Get the list of 
   * components that are in the environment/stack and then use this to filter the
   * list of products.
   */
return """
  try {
    product_map = $product_map
    mdata = $metadata_map

    product_list = ['']
    component_list = ['']

    if ((ENVIRONMENT == '') || (STACK_NAME == '')) {
      component_list = ['<Environment or Stack blank>']
    } else {
      for (e in mdata[ENVIRONMENT][STACK_NAME]) {
        for (prod in product_map) {
          if (prod.value.contains(e.key)) {
            product_list += prod.key
          }
        }
      }
    }
    return product_list.sort()
  } catch(Exception ex) {
    return ['Products failed to load - ' + ex.toString()]
  }
"""
}

String getComponentScript() {
  mdata = metadata()
  product_map = buildQuotedHashMap(mdata['productmap'])
  metadata_map = buildQuotedHashMap(mdata['fulltree'])

  /*
   * Filter the list of components in the stack based on the product selected
   */
return """
  try {
    product_map = $product_map
    mdata = $metadata_map

    component_list = ['']

    if ((ENVIRONMENT == '') || (STACK_NAME == '')) {
      component_list = ['<Environment or Stack blank>']
    } else {
      tmp_component_list = []
      for (e in mdata[ENVIRONMENT][STACK_NAME]) {
        tmp_component_list += e.key
      }
      for (c in product_map[PRODUCT]) {
        if (c in tmp_component_list) {
          component_list += c
        }
      }
    }
    return component_list.sort()
  } catch(Exception ex) {
    return ['Component failed to load - ' + ex.toString()]
  }
"""
}

String getArtifactScript() {
  map_json = artifactComponentMap()
  artifact_component_map = buildQuotedHashMap(map_json)

return """
  try {
    artifact_component_map = $artifact_component_map
    artifact_list = []

    for (artif in artifact_component_map) {
      for (comp in artif.value) {
        if (comp == ROLE) {
          artifact_list += artif.key
        }
      }
    }
    if (artifact_list.size() == 0) { 
      artifact_list = ['No known artifacts for this role/component']
    } 
    return artifact_list
  } catch(Exception ex) {
    return ['Artifact failed to load - ' + ex.toString()]
  }
"""
}

String getRegionScript() {
  mdata = metadata()
  metadata_map = buildQuotedHashMap(mdata['fulltree'])
  print "getRegionScript():\n"

return """
  try {
    mdata = $metadata_map
    region_list = ['all']
    if ((ENVIRONMENT == '') ||
        (STACK_NAME == '') ||
        (ROLE == '')) {
      region_list = ['NA - Environment or Stack or Role empty']
    } else {
      for (e in mdata[ENVIRONMENT][STACK_NAME][ROLE]) {
        region_list += e.key
      }
    }
    return region_list
  } catch(Exception ex) {
    //return ['Regions failed to load - ' + ex.toString()]
    return ['']
  }
"""
}
