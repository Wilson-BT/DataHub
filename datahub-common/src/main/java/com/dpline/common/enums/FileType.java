package com.dpline.common.enums;

public enum FileType {

    XLS("xls"),
    XLSX("xlsx"),
    CSV("csv"),
    JSON("json");

    private String type;

    FileType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public static FileType getFileType(String type) {
        for (FileType fileType : FileType.values()) {
            if (fileType.getType().equals(type)) {
                return fileType;
            }
        }
        return null;
    }
}
