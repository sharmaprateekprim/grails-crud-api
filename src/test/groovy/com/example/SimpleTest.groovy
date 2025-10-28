package com.example

import spock.lang.Specification

class SimpleTest extends Specification {
    
    def "simple test that should pass"() {
        given: "a simple calculation"
        def a = 2
        def b = 3
        
        when: "we add them"
        def result = a + b
        
        then: "result should be 5"
        result == 5
    }
    
    def "test string operations"() {
        given: "a string"
        def str = "Hello World"
        
        when: "we get its length"
        def length = str.length()
        
        then: "length should be correct"
        length == 11
        str.contains("World")
    }
}
