package ua.kpi.editor.client.remote;

public record Snippet(Long id, String trigger, String body, String language) {

    public static final String ANY_LANGUAGE = "any";

    public boolean appliesTo(String fileLanguage) {
        return ANY_LANGUAGE.equals(language) || language.equalsIgnoreCase(fileLanguage);
    }
}
