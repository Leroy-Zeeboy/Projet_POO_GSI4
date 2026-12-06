package com.example.etatCivilPlus.document.enums;

public enum DocumentCommandType {
    PDF_GENERATE("document.pdf.generate");

    private final String commandName;

    DocumentCommandType(String commandName) {
        this.commandName = commandName;
    }

    public String commandName() {
        return commandName;
    }
}
