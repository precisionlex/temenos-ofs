package com.precisionlex.util;

import com.precisionlex.OfsObjectMapper;
import com.precisionlex.OfsOverride;
import com.precisionlex.OfsTransactionResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OverrideDeserializationTest {

    private static final String SINGLE_OVERRIDE_RESPONSE =
            "PI263271578Q9DJP//4/{PI-UNAUTH.OVERDRAFT}Account 1000000001 unauthorised overdraft of 9999990113? "
                    + "available 9887? Requested 10000000000.00 EUR? locked amount 0 ? overall overdraft 9999990113 "
                    + "(Override ID - PI-UNAUTH.OVERDRAFT)}}Override}O-11541,"
                    + "PAYMENT.ORDER.PRODUCT:1:1=ACTRFSELF,DEBIT.ACCOUNT:1:1=1000000001,"
                    + "ORDERING.REFERENCE:1:1=SMTEST02,STATUS.REASON.CODE:1:1=MS03,CO.CODE:1:1=LT0010001";

    private static final String MULTIPLE_OVERRIDES_RESPONSE =
            "PI260440XQN2HRPZ/BNXVIB263327904531758.00/4/"
                    + "{EB-BNX.INSUFFICIENT.FUNDS}Insufficient funds for Payment}}Override}O-12983"
                    + "{AC-ACCOUNT.INACTIVE}Account is in inactive status}}Override}O-12158"
                    + "{1000000001}1000000001}}Override}"
                    + "{1000000002}1000000002}}Override}"
                    + "{PI-UNAUTH.OVERDRAFT}Account 1000000001 unauthorised overdraft of 1000005? available 0? "
                    + "Requested 1000005.00 EUR? locked amount 0 ? overall overdraft 1000005}}Override}O-11541,"
                    + "PAYMENT.ORDER.PRODUCT:1:1=ACTRF,DEBIT.ACCOUNT:1:1=1000000001,ORDERING.REFERENCE:1:1=SMTEST05,"
                    + "OVERRIDE:1:1=AC-ACCOUNT.INACTIVE}Account & is in inactive status,"
                    + "OVERRIDE:2:1=1000000001},CO.CODE:1:1=LT0010001";

    private final OfsObjectMapper mapper = new OfsObjectMapper();

    @Test
    void testEveryEntryIsReturnedInOrderWithFiveFields() {
        OfsTransactionResponse response = mapper.readTransactionResponse(MULTIPLE_OVERRIDES_RESPONSE);

        assertEquals("PI260440XQN2HRPZ", response.getRecordId());
        assertEquals("4", response.getStatus());
        assertTrue(response.isOverride());

        List<OfsOverride> overrides = response.getOverrides();
        assertEquals(5, overrides.size());

        assertEquals("EB-BNX.INSUFFICIENT.FUNDS", overrides.get(0).getId());
        assertEquals("Insufficient funds for Payment", overrides.get(0).getMessage());
        assertEquals("", overrides.get(0).getWarningAnswerChoice());
        assertEquals("Override", overrides.get(0).getType());
        assertEquals("O-12983", overrides.get(0).getCode());

        assertEquals("AC-ACCOUNT.INACTIVE", overrides.get(1).getId());
        assertEquals("Account is in inactive status", overrides.get(1).getMessage());
        assertEquals("O-12158", overrides.get(1).getCode());

        assertEquals("PI-UNAUTH.OVERDRAFT", overrides.get(4).getId());
        assertTrue(overrides.get(4).getMessage().startsWith("Account 1000000001 unauthorised overdraft of 1000005?"));
        assertEquals("O-11541", overrides.get(4).getCode());
    }

    @Test
    void testVariableEntriesAreReturnedToo() {
        OfsTransactionResponse response = mapper.readTransactionResponse(MULTIPLE_OVERRIDES_RESPONSE);

        OfsOverride variable = response.getOverrides().get(2);
        assertEquals("1000000001", variable.getId());
        assertEquals("1000000001", variable.getMessage());
        assertEquals("", variable.getWarningAnswerChoice());
        assertEquals("Override", variable.getType());
        assertEquals("", variable.getCode());

        assertEquals("1000000002", response.getOverrides().get(3).getId());
    }

    @Test
    void testSingleOverride() {
        OfsTransactionResponse response = mapper.readTransactionResponse(SINGLE_OVERRIDE_RESPONSE);

        assertEquals("PI263271578Q9DJP", response.getRecordId());
        assertTrue(response.isOverride());
        assertEquals(1, response.getOverrides().size());
        assertEquals("PI-UNAUTH.OVERDRAFT", response.getOverrides().get(0).getId());
        assertEquals("O-11541", response.getOverrides().get(0).getCode());
    }

    @Test
    void testReplyInTheFormatSitIsConfiguredToReturn() {
        OfsTransactionResponse response = mapper.readTransactionResponse(
                "PI260460N92LLZ9S//4/"
                        + "{EB-BNX.INSUFFICIENT.FUNDS}Insufficient funds for Payment (Override ID - EB-BNX.INSUFFICIENT.FUNDS)}}Override}O-12983"
                        + "{AC-ACCOUNT.INACTIVE}Account is in inactive status (Override ID - AC-ACCOUNT.INACTIVE)}}Override}O-12158"
                        + "{Override with code: &}Override with code: -1}}Override}"
                        + "{PI-UNAUTH.OVERDRAFT}Account 1000000001 unauthorised overdraft of 1000010? available 0? "
                        + "Requested 1000010.00 EUR? locked amount 0 ? overall overdraft 1000010 "
                        + "(Override ID - PI-UNAUTH.OVERDRAFT)}}Override}O-11541,"
                        + "ORDERING.REFERENCE:1:1=SMTEST10,OVERRIDE:2:1=Override with code: &}{-1,CO.CODE:1:1=LT0010001");

        assertEquals("PI260460N92LLZ9S", response.getRecordId());
        assertEquals(4, response.getOverrides().size());

        OfsOverride first = response.getOverrides().get(0);
        assertEquals("EB-BNX.INSUFFICIENT.FUNDS", first.getId());
        assertEquals("Insufficient funds for Payment (Override ID - EB-BNX.INSUFFICIENT.FUNDS)", first.getMessage());
        assertEquals("", first.getWarningAnswerChoice());
        assertEquals("Override", first.getType());
        assertEquals("O-12983", first.getCode());

        OfsOverride bug = response.getOverrides().get(2);
        assertEquals("Override with code: &", bug.getId());
        assertEquals("Override with code: -1", bug.getMessage());
        assertEquals("", bug.getCode());

        assertEquals("PI-UNAUTH.OVERDRAFT", response.getOverrides().get(3).getId());
        assertEquals("O-11541", response.getOverrides().get(3).getCode());
        assertEquals("SMTEST10", response.getFieldValue("ORDERING.REFERENCE"));
    }

    @Test
    void testSameOverrideCodeSentTwiceIsReturnedTwice() {
        OfsTransactionResponse response = mapper.readTransactionResponse(
                "PI1//4/{PI-UNAUTH.OVERDRAFT}Account 1000000001 overdraft}}Override}O-11541"
                        + "{PI-UNAUTH.OVERDRAFT}Account 1000000002 overdraft}}Override}O-11541,CO.CODE:1:1=LT0010001");

        assertEquals(2, response.getOverrides().size());
    }

    @Test
    void testEntryWithFewerFieldsGetsEmptyValues() {
        OfsTransactionResponse response = mapper.readTransactionResponse("PI1//4/{ABC}Some text,CO.CODE:1:1=LT0010001");

        assertEquals(1, response.getOverrides().size());
        OfsOverride entry = response.getOverrides().get(0);
        assertEquals("ABC", entry.getId());
        assertEquals("Some text", entry.getMessage());
        assertEquals("", entry.getWarningAnswerChoice());
        assertEquals("", entry.getType());
        assertEquals("", entry.getCode());
    }

    @Test
    void testTextBeforeTheFirstBracketIsNotAnEntry() {
        OfsTransactionResponse response = mapper.readTransactionResponse("PI1//4/NOTE{ABC}Some text}}Override}O-1");

        assertEquals(1, response.getOverrides().size());
        assertEquals("ABC", response.getOverrides().get(0).getId());
    }

    @Test
    void testOverridesAreOnlyParsedForStatusFour() {
        OfsTransactionResponse error = mapper.readTransactionResponse("PI1//-1/{ABC}Some text}}Override}O-1");
        OfsTransactionResponse accepted = mapper.readTransactionResponse("PI1//1/{ABC}Some text}}Override}O-1");

        assertFalse(error.isOverride());
        assertTrue(error.getOverrides().isEmpty());
        assertTrue(accepted.getOverrides().isEmpty());
        assertEquals("{ABC}Some text}}Override}O-1", error.getErrorCode());
    }

    @Test
    void testExistingBehaviourIsUnchangedForOverrideResponses() {
        OfsTransactionResponse response = mapper.readTransactionResponse(SINGLE_OVERRIDE_RESPONSE);

        assertTrue(response.isSuccess());
        assertFalse(response.isError());
        assertTrue(response.getErrorCode().startsWith("{PI-UNAUTH.OVERDRAFT}Account 1000000001"));
        assertTrue(response.getErrorCode().endsWith("}}Override}O-11541"));
    }

    @Test
    void testFieldsAfterTheOverridesAreStillParsed() {
        OfsTransactionResponse response = mapper.readTransactionResponse(MULTIPLE_OVERRIDES_RESPONSE);

        assertEquals("SMTEST05", response.getFieldValue("ORDERING.REFERENCE"));
        assertEquals("LT0010001", response.getFieldValue("CO.CODE"));
    }

    @Test
    void testAcceptedResponseHasNoOverrides() {
        OfsTransactionResponse response = mapper.readTransactionResponse(
                "ACC1000001/TXN202501170001.00/1,CURRENCY:1:1=EUR");

        assertFalse(response.isOverride());
        assertTrue(response.getOverrides().isEmpty());
    }

    @Test
    void testErrorResponseHasNoOverrides() {
        OfsTransactionResponse response = mapper.readTransactionResponse("//-1/MISSING ACCOUNT RECORD");

        assertFalse(response.isOverride());
        assertTrue(response.isError());
        assertTrue(response.getOverrides().isEmpty());
    }

    @Test
    void testEmptyResponseHasNoOverrides() {
        assertTrue(mapper.readTransactionResponse("").getOverrides().isEmpty());
        assertTrue(mapper.readTransactionResponse(null).getOverrides().isEmpty());
    }
}
