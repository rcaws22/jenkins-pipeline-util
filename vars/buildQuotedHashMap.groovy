/*
 * Copyright 2020 Google LLC. This software is provided as-is, without warranty or 
 * representation for any use or purpose. Your use of it is subject to your 
 * agreement with Google.
 *
 * 
 */

def iter_hm(map) {
  quote_char = "'"
  def outmap = [:]
  for (e in map) {
    //print "elem is:  " + e.key + " - " + e.value + ": " + e.value.getClass() + "\n"
    if ((e.value.getClass() == java.util.HashMap) ||
       (e.value.getClass() == java.util.LinkedHashMap)) {
      tmpmap = iter_hm(e.value)
      outmap[quote_char + e.key + quote_char] = tmpmap
      //outmap.put(quote_char + e.key + quote_char, tmpmap)
    } else if ((e.value.getClass() == java.util.List) || 
        (e.value.getClass() == java.util.ArrayList)) {
      outmap[quote_char + e.key + quote_char] = []
      for (i in e.value) {
        outmap[quote_char + e.key + quote_char] += quote_char + i + quote_char
      }
    } else {
      outmap[quote_char + e.key + quote_char] = quote_char + e.value + quote_char
      //outmap.put(quote_char + e.key + quote_char, quote_char + e.value + quote_char)
    }
  }
  //print "outmap is now:       " + outmap.inspect() + "\n"
  return outmap
}

def call(HashMap hashmap) {
  quoted_map = iter_hm(hashmap)
  return quoted_map
}
