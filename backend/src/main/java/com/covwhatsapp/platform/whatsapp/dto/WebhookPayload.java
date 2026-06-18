package com.covwhatsapp.platform.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WebhookPayload {
    private String object;
    private List<Entry> entry;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Entry {
        private String id;
        private List<Change> changes;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Change {
        private Value value;
        private String field;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Value {
        @JsonProperty("messaging_product")
        private String messagingProduct;
        private Metadata metadata;
        private List<Contact> contacts;
        private List<WhatsAppMessage> messages;
        private List<Status> statuses;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Metadata {
        @JsonProperty("display_phone_number")
        private String displayPhoneNumber;
        @JsonProperty("phone_number_id")
        private String phoneNumberId;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Contact {
        private Profile profile;
        @JsonProperty("wa_id")
        private String waId;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Profile {
            private String name;
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class WhatsAppMessage {
        private String from;
        private String id;
        private String timestamp;
        private String type;
        private Text text;
        private Image image;
        private Audio audio;
        private Document document;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Text {
            private String body;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Image {
            private String id;
            @JsonProperty("mime_type")
            private String mimeType;
            private String caption;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Audio {
            private String id;
            @JsonProperty("mime_type")
            private String mimeType;
        }

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Document {
            private String id;
            @JsonProperty("mime_type")
            private String mimeType;
            private String filename;
            private String caption;
        }
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Status {
        private String id;
        @JsonProperty("recipient_id")
        private String recipientId;
        private String status;
        private String timestamp;
    }
}
