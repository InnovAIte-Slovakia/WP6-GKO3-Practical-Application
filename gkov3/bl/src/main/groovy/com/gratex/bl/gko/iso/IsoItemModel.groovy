package com.gratex.bl.gko.iso

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Model with common attributes of all ISO items. Serves as a common read only/calculated data source when query is needed across ISO items of different types.
 */
@CompileStatic
@Component
class IsoItemModel extends EntityModel {
    @Autowired @Lazy
    IsoDocumentInterface isoDocumentInterface

    @Autowired @Lazy
    EntityRepository allEntitiesStatesRepository

    @Override
    def init() {
        DslObject result = from(isoDocumentInterface.model,
                object([
                        classType: string().required()
                            .description("The class type discriminator identifying the kind of ISO item (e.g. AUD, FIN, INC, ISM, RAC)."),
                        workflow : string().ref(allEntitiesStatesRepository)
                ])
        ).json(false)
                .description("Read-only cross-type model exposing common attributes of all ISO items. Used for queries that span multiple ISO item types (audit, finding, incident, ISM document, resulting action). Init and save rules are cleared — this model is not used for write operations.")
        if (result.initRules != null)
            result.initRules.clear()
        if (result.saveRules != null)
            result.saveRules.clear()
        return result
    }
}