// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko.request

import com.gratex.bl.gko.GkoEnumEntity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component


import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class ComputerTypeModel extends EntityModel {
    @Autowired
    GkoEnumEntity gkoEnumEntity

    @Override
    def init() {
        from(gkoEnumEntity.model, object([:]).name('Computer Type').description('Lookup table of computer hardware configurations that can be requested for a new employee (e.g. office PC, developer workstation, notebook variants in Windows and Ubuntu)')).json(false)
    }

    /*List<? extends Map> data() {
        [
                [
                        code: "OffPcWin1",
                        name: {
                            en: "Office Computer Windows Variant1 4GBRAM/320GB"
                        }
                ], [
                        code: "OffPcWin2",
                        name: {
                            en: "Office Computer Windows Variant2 8GBRAM/500GB"
                        }
                ], [
                        code: "DevPcWin1",
                        name: {
                            en: "Developer Computer Windows Variant1 8GBRAM/500GB"
                        }
                ], [
                        code: "DevPcWin2",
                        name: {
                            en: "Developer Computer Windows Variant2 16-32GBRAM/ITB"
                        }
                ], [
                        code: "OffNtbWin1",
                        name: {
                            en: "Office Notebook Windows Variant1 8GB/500GB"
                        }
                ], [
                        code: "OffNtbWin2",
                        name: {
                            en: "Office Notebook Windows Variant2 16-32GB/2x500GB"
                        }
                ], [
                        code: "DevNtbWin1",
                        name: {
                            en: "Office Notebook Windows Variant1 8GB/500GB"
                        }
                ], [
                        code: "DevNtbWin2",
                        name: {
                            en: "Office Notebook Windows Variant2 16-32GB/2x500GB"
                        }
                ], [
                        code: "DevPcUbu1",
                        name: {
                            en: "Developer Computer Ubuntu Variant1 8GBRAM/500GB"
                        }
                ], [
                        code: "DevPcUbu2",
                        name: {
                            en: "Developer Computer Ubuntu Variant2 16-32GBRAM/ITB"
                        }
                ], [
                        code: "DevNtbUbu1",
                        name: {
                            en: "Office Notebook Ubuntu Variant1 8GB/500GB"
                        }
                ], [
                        code: "DevNtbUbu2",
                        name: {
                            en: "Office Notebook Ubuntu Variant2 16-32GB/2x500GB"
                        }
                ]
// TODO: insert data here
        ]
    }*/
}
