package com.gratex.bl.controller

import groovy.transform.CompileStatic
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@CompileStatic
@RestController
@RequestMapping([
        '/enum/{controller}',
        '/security/{controller}',
        '/common/{controller}',
        '/pm/{controller}',
        '/brq/{controller}',
        '/public/{controller}',
        '/doc/{controller}',
        '/iso/{controller}',
        '/ui/{controller}',
        '/report/{controller}',
])
class AppGenericRestController extends JsonGenericRestController {

}