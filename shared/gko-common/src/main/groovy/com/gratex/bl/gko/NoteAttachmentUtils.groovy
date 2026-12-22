// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.gko

import com.gratex.bl.object.ListExt
import com.gratex.bl.util.CloneUtils
import groovy.transform.CompileStatic

@CompileStatic
class NoteAttachmentUtils {

    static Object copyForNewNote(Object attachments) {
        if (!(attachments instanceof List))
            return attachments

        Object copy = CloneUtils.clone(attachments)
        for (Object item : (List) copy) {
            if (item instanceof Map)
                ((Map) item).remove('docFileId')
        }

        if (copy instanceof ListExt) {
            ListExt result = ((ListExt) copy).createEmpty()
            result.addAll((List) copy)
            return result
        }
        return copy
    }

    /**
     * Compares two attachment lists by the set of their dmsId values (order and other attachment fields ignored).
     * A null or empty list is equal to another null or empty list.
     */
    static boolean sameDmsIds(Object stored, Object incoming) {
        return dmsIds(stored) == dmsIds(incoming)
    }

    private static Set<String> dmsIds(Object attachments) {
        Set<String> ids = new HashSet<String>()
        if (attachments instanceof List) {
            for (Object item : (List) attachments) {
                if (item instanceof Map) {
                    Object id = ((Map) item).get('dmsId')
                    ids.add(id == null ? null : id.toString())
                }
            }
        }
        return ids
    }
}
