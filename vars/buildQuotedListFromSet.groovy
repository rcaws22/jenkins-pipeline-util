/*
 * Copyright 2020 Google LLC. This software is provided as-is, without warranty or 
 * representation for any use or purpose. Your use of it is subject to your 
 * agreement with Google.
 *
 * 
 */

//List buildQuotedListFromList(List values){
//def call(List values) {

def call(LinkedHashSet values) {
  List quoted_values = []
  for (value in values) {
    quoted_values.add("\""+value+"\"")
  }
  return quoted_values
}

