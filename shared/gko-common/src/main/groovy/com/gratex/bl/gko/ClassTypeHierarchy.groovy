package com.gratex.bl.gko

import groovy.transform.CompileStatic

@CompileStatic
interface ClassTypeHierarchy extends ClassType{
    List<String> getParentClassTypes()
}