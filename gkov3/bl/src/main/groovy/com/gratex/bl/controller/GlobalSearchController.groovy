package com.gratex.bl.controller

import com.gratex.bl.gko.global.GlobalSearchService
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.rql.mongo.Rql2Mongo
import groovy.transform.CompileStatic
import org.bson.Document
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseBody

@Controller
@CompileStatic
@RequestMapping(value = "/global/search")
class GlobalSearchController {

    @Autowired
    EntityService gkoUserInfoService

    @Autowired
    GlobalSearchService globalSearchService

    @ResponseBody
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    def search() {
        def rqlRequest = gkoUserInfoService.tctx().httpContext.rqlRequest()
        def rql2Mongo = Rql2Mongo.call(rqlRequest)

        Document filter = (Document) rql2Mongo.filter

        String query = extractQuery(filter)
        List<String> classTypes = extractClassTypes(filter)

        // Rql2Mongo.getLimit(default) returns limit, getSkip() returns offset/skip
        // But RQL format is limit(offset,size) - first is offset, second is size
        // So we need to swap: getSkip() gives offset, getLimit() gives size
        int offset = Math.max(0, rql2Mongo.getSkip())
        int size = rql2Mongo.getLimit(15)

        // If both are provided (limit(offset,size)), swap to match RQL semantics
        if (rql2Mongo.getSkip() >= 0 && rql2Mongo.getLimit(-1) != -1) {
            offset = rql2Mongo.getLimit(-1)
            size = rql2Mongo.getSkip()
        }

        return globalSearchService.search(query, classTypes, size, offset)
    }

    /**
     * Extracts the full-text search phrase from the RQL filter Document.
     *
     * text(TASK_000035)
     *   -> filter = { "$text": { "$search": "TASK_000035" } }
     *
     * text(TASK_000035)&in(classType,(TSK,ABS))
     *   -> filter = { "$and": [ { "$text": { "$search": "TASK_000035" } }, { "classType": { "$in": [...] } } ] }
     */
    private static String extractQuery(Document filter) {
        if (filter == null) return null

        // direct: { "$text": { "$search": "..." } }
        if (filter.containsKey('$text')) {
            return ((Document) filter.get('$text')).getString('$search')
        }

        // inside $and: [ { "$text": { "$search": "..." } }, ... ]
        if (filter.containsKey('$and')) {
            for (Document entry : (List<Document>) filter.get('$and')) {
                if (entry.containsKey('$text')) {
                    return ((Document) entry.get('$text')).getString('$search')
                }
            }
        }

        return null
    }

    /**
     * Extracts classType filter values from the RQL filter Document.
     *
     * in(classType,(TSK,ABS,CMT))
     *   -> { "classType": { "$in": ["TSK", "ABS", "CMT"] } }
     *
     * Returns empty list if no classType filter is present (= search all).
     */
    private static List<String> extractClassTypes(Document filter) {
        if (filter == null) return []

        // direct: { "classType": { "$in": [...] } }
        if (filter.containsKey('classType')) {
            return (List<String>) ((Document) filter.get('classType')).get('$in')
        }

        // inside $and: [ ..., { "classType": { "$in": [...] } } ]
        if (filter.containsKey('$and')) {
            for (Document entry : (List<Document>) filter.get('$and')) {
                if (entry.containsKey('classType')) {
                    return (List<String>) ((Document) entry.get('classType')).get('$in')
                }
            }
        }

        return []
    }
}
