package com.io.stud.studio.controller.dto.subject;

import java.util.List;

public record SubjectMaterialsRequest(
        List<String> materialTypes,
        String textbookPublisher,
        String problemBookName,
        String printPageCount
) {
}
