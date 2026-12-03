package com.nassimokba.model;

import com.nassimokba.MimeType;
import lombok.Builder;
import lombok.Getter;

import java.nio.file.Path;

@Getter
@Builder
public class Attachment {
    private final String name;
    private final MimeType mimeType;
    private final byte[] content;
    private final Path path;
}