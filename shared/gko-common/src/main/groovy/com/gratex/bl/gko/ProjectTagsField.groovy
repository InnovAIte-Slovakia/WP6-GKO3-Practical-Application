// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.dsl.DslArray
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic

import java.text.Normalizer

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Shared projectTags field for task-based entities.
 *
 * The field accepts existing project tag codes as well as free text. Free text is
 * normalized to a lower-case code without spaces and diacritics, prefixed with the
 * parent project code and resolved against the project tag dictionary. Missing tags
 * are created on the parent project during save.
 */
@CompileStatic
trait ProjectTagsField {

    abstract EntityRepository getProjectTagRepository()

    DslArray projectTagsField() {
        DslArray field = array(string().ref(getProjectTagRepository(), false))
        field.description("Tags classifying the task. Accepts existing project tag codes or free text; free text is normalized to a lower-case code without spaces and diacritics, prefixed with the parent project code and resolved to a project tag.")
        return field
    }

    DslObject projectTagsRule(DslObject model) {
        ProjectTagsField self = this
        return model.saveRule(function('resolveProjectTags')
                .name('Resolve Project Tags')
                .description('''\
Takes the projectTags values sent by the UI, which may be existing project tag codes or free text. \
Free text is converted to a lower-case code without spaces and diacritics and prefixed with the task's parent \
project code. If that code already exists in the project tag dictionary it is reused; otherwise a new project tag \
is created on the task's parent project. The value in projectTags is always replaced with the resolved tag code.'''), ctx -> {
            self.resolveProjectTags(ctx)
        })
    }

    void resolveProjectTags(RuleContext ctx) {
        List<String> tags = (List<String>) ctx.entityMap.get('projectTags')
        if (tags == null || tags.isEmpty())
            return

        String project = ctx.entityMap.string('parentProject')
        if (project == null) {
            ListExt<MapExt> path = ctx.entityMap.list('path')
            MapExt projectItem = path?.findAll { MapExt item -> item.string('classType') == 'PRJ' }?.max { MapExt item -> item.int32('level') }
            project = projectItem?.string('parentId')
        }

        EntityService projectTagService = ApplicationEnvironment.applicationContext.getBean('projectTagService', EntityService)
        Map<String, String> resolvedCodes = [:]

        for (int i = 0; i < tags.size(); i++) {
            String tag = tags.get(i)
            if (tag == null || tag.isBlank())
                continue

            String code = tag
            MapExt existing = getProjectTagRepository().find(Filters.eq('code', tag)).securityFilter(false).first()
            if (existing == null) {
                String normalized = normalizeProjectTagCode(tag)
                if (normalized.isEmpty()) {
                    ctx.error("Cannot derive a project tag code from '${tag}'")
                    continue
                }
                if (project == null) {
                    ctx.error("Cannot create project tag '${tag}' because the task has no parent project")
                    continue
                }

                String projectTagCode = "${project}-${normalized}"
                code = resolvedCodes.get(projectTagCode)
                if (code == null) {
                    MapExt existingTag = getProjectTagRepository().find(Filters.eq('code', projectTagCode)).securityFilter(false).first()
                    if (existingTag != null) {
                        code = projectTagCode
                    } else {
                        MapExt created = projectTagService.create([
                                code   : projectTagCode,
                                name   : tag,
                                project: project
                        ])
                        code = created?.string('code')
                        if (code == null) {
                            ctx.error("Failed to create project tag '${tag}'")
                            continue
                        }
                    }
                    resolvedCodes.put(projectTagCode, code)
                }
            }

            tags.set(i, code)
        }
    }

    String normalizeProjectTagCode(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll('\\p{M}+', '')
                .toLowerCase(Locale.ROOT)
                .replaceAll('\\s+', '')
    }
}
