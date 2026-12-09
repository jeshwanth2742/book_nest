package com.booknest.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {
    /** Natural-language reply shown in the chat bubble. */
    private String reply;

    /** Real books from the BookNest catalogue that back up the reply (never hallucinated). */
    private List<BookDTO> books;

    /** True when Gemini generated the reply; false when a deterministic fallback was used. */
    private boolean aiGenerated;
}
