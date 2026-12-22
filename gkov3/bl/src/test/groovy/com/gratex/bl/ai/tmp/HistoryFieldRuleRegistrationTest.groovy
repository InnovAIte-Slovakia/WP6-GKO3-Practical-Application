// Generated/modified by AI Kilo Code 7.8.32, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.ai.tmp

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.gko.CommentField
import com.gratex.bl.gko.CommentModel
import com.gratex.bl.gko.CommunicationField
import com.gratex.bl.gko.CommunicationModel
import com.gratex.bl.interfaces.RuleContext
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Verifies that history fields register exactly one save rule.
 *
 * A history field used to register both saveCommunication/saveComment and
 * saveHistoryCommunication/saveHistoryComment, which produced two communication/comment
 * records per write. These tests execute every registered input rule and assert that only
 * the history rule runs.
 */
@CompileStatic
class HistoryFieldRuleRegistrationTest {

    @CompileStatic
    static class FakeCommunicationField implements CommunicationField {
        CommunicationModel communicationModel
        int plainCalls
        int historyCalls

        @Override
        CommunicationModel getCommunicationModel() {
            return communicationModel
        }

        @Override
        void saveCommunication(RuleContext ctx, String type) {
            plainCalls++
        }

        @Override
        void saveHistoryCommunication(RuleContext ctx, String type) {
            historyCalls++
        }

        void runInputRules(DslObject field) {
            field.inputRules.values().each { it.right().accept(null) }
        }
    }

    @CompileStatic
    static class FakeCommentField implements CommentField {
        CommentModel commentModel
        int plainCalls
        int historyCalls

        @Override
        CommentModel getCommentModel() {
            return commentModel
        }

        @Override
        void saveComment(RuleContext ctx, String type) {
            plainCalls++
        }

        @Override
        void saveHistoryComment(RuleContext ctx, String type) {
            historyCalls++
        }

        void runInputRules(DslObject field) {
            field.inputRules.values().each { it.right().accept(null) }
        }
    }

    @Test
    void historyCommunicationFieldRegistersOnlyHistoryRule() {
        FakeCommunicationField model = new FakeCommunicationField(
                communicationModel: communicationModel())
        DslObject field = (DslObject) model.historyCommunicationField('description')

        assert field.inputRules.keySet() == ['saveHistoryCommunicationField'] as Set
        assert !field.inputRules.containsKey('saveCommunicationField')

        model.runInputRules(field)
        assert model.historyCalls == 1
        assert model.plainCalls == 0
    }

    @Test
    void plainCommunicationFieldRegistersOnlyPlainRule() {
        FakeCommunicationField model = new FakeCommunicationField(
                communicationModel: communicationModel())
        DslObject field = (DslObject) model.communicationField('comment')

        assert field.inputRules.keySet() == ['saveCommunicationField'] as Set
        assert !field.inputRules.containsKey('saveHistoryCommunicationField')

        model.runInputRules(field)
        assert model.plainCalls == 1
        assert model.historyCalls == 0
    }

    @Test
    void historyCommentFieldRegistersOnlyHistoryRule() {
        FakeCommentField model = new FakeCommentField(commentModel: commentModel())
        DslObject field = (DslObject) model.historyCommentField('description')

        assert field.inputRules.keySet() == ['saveHistoryComment'] as Set
        assert !field.inputRules.containsKey('saveComment')

        model.runInputRules(field)
        assert model.historyCalls == 1
        assert model.plainCalls == 0
    }

    @Test
    void plainCommentFieldRegistersOnlyPlainRule() {
        FakeCommentField model = new FakeCommentField(commentModel: commentModel())
        DslObject field = (DslObject) model.commentField('comment')

        assert field.inputRules.keySet() == ['saveComment'] as Set
        assert !field.inputRules.containsKey('saveHistoryComment')

        model.runInputRules(field)
        assert model.plainCalls == 1
        assert model.historyCalls == 0
    }

    private static CommunicationModel communicationModel() {
        DslObject note = object([
                text       : json(),
                type       : string().defaultValue('comment').calculated(),
                attachments: array(object()),
        ]).json(false)
        DslObject model = object([
                note    : note,
                parentId: string(),
        ]).json(false)

        CommunicationModel communicationModel = new CommunicationModel()
        communicationModel.dslModelItem = model
        return communicationModel
    }

    private static CommentModel commentModel() {
        DslObject note = object([
                text       : json(),
                type       : string().defaultValue('comment').calculated(),
                attachments: array(object()),
        ]).json(false)
        DslObject model = object([
                note    : note,
                parentId: string(),
        ]).json(false)

        CommentModel commentModel = new CommentModel()
        commentModel.dslModelItem = model
        return commentModel
    }
}
