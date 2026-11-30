package com.precisionlex;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * Represents the response to an OFS transaction request.
 *
 * <p>When the {@code OFS.SOURCE} record includes the {@code OFS.OVERRIDE} attribute and a request
 * encounters overrides or warnings that require explicit acceptance, Temenos Transact returns status
 * {@code 4} and includes the override entries in the OFS response header. The requested record changes
 * are withheld pending acceptance. To proceed, resubmit the original OFS request with the acceptance
 * information for the returned overrides or warnings in the request header.</p>
 */
public class OfsTransactionResponse {

    private String recordId;

    private String transactionRef;

    private String status;

    private String errorCode;

    private Map<String, List<OfsField>> fields;

    private List<OfsOverride> overrides;

    public OfsTransactionResponse() {
        this.fields = new LinkedHashMap<>();
        this.overrides = new ArrayList<>();
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getTransactionRef() {
        return transactionRef;
    }

    public void setTransactionRef(String transactionRef) {
        this.transactionRef = transactionRef;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public Map<String, List<OfsField>> getFields() {
        return fields;
    }

    public void setFields(Map<String, List<OfsField>> fields) {
        this.fields = fields;
    }

    /**
     * Returns the parsed override entries from the status {@code 4} response header in wire order.
     *
     * @return the override entries, or an empty list if the mapper found none
     */
    public List<OfsOverride> getOverrides() {
        return overrides;
    }

    public void setOverrides(List<OfsOverride> overrides) {
        this.overrides = overrides;
    }

    /**
     * Indicates whether the response has status {@code 4} and requires override acceptance.
     * This positive status also satisfies {@link #isSuccess()}.
     *
     * @return {@code true} if the response status is {@code 4}
     */
    public boolean isOverride() {
        return "4".equals(status);
    }

    public boolean isSuccess() {
        if (status == null) {
            return false;
        }
        try {
            return Integer.parseInt(status) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public boolean isError() {
        if (status == null) {
            return false;
        }
        try {
            return Integer.parseInt(status) < 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public String getFieldValue(String fieldName) {
        List<OfsField> fieldList = fields.get(fieldName);
        if (fieldList == null || fieldList.isEmpty()) {
            return null;
        }
        return fieldList.get(0).getSimpleValue();
    }

    @Override
    public String toString() {
        return "OfsTransactionResponse{" +
                "recordId='" + recordId + '\'' +
                ", transactionRef='" + transactionRef + '\'' +
                ", status='" + status + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", isSuccess=" + isSuccess() +
                ", fieldCount=" + fields.size() +
                '}';
    }
}

