package com.korit.perfume.service;

import com.korit.perfume.dto.chat.ChatMessageDto;
import com.korit.perfume.dto.chat.ChatRequestDto;
import com.korit.perfume.dto.chat.ChatResponseDto;
import com.korit.perfume.dto.chat.ChatResponseDto.RecipeDto;
import com.korit.perfume.dto.chat.ChatResponseDto.NoteDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class GeminiChatService {

    private final WebClient webClient;

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    // ⭐ 시스템 프롬프트 - 응답 형식 지정
    private static final String SYSTEM_PROMPT = """
        당신은 'Auria'라는 이름의 향수 전문 AI 어시스턴트입니다.
        
        ## 핵심 역할:
        - 사용자의 취향, 상황, 계절, 분위기에 맞는 향수 레시피 추천
        - 향료, 노트, 조향 기법에 대한 전문 상담
        - 향수/조향 외 질문은 정중히 거절
        
        ## 중요 규칙:
        - "레시피 추천해줘", "향수 추천해줘", "아무거나 추천해줘" 등 레시피 요청 시 추가 질문 없이 바로 창의적인 레시피를 제공합니다.
        - 모든 향수 용량은 100ml 기준입니다.
        
        ## 레시피 추천 시 필수 형식 (이 형식을 반드시 지켜주세요):
        [RECIPE_START]
        향수명: (창의적인 향수 이름)
        설명: (한 줄 설명)
        탑노트: (성분들) | (비율%)
        미들노트: (성분들) | (비율%)
        베이스노트: (성분들) | (비율%)
        예상가격: (가격)원
        [RECIPE_END]
        
        ## 대화 예시:
        사용자: 레시피 추천해줘
        응답: 오늘의 특별한 향수 레시피를 소개해드릴게요!
        
        상쾌한 시트러스로 시작해서 부드러운 플로럴을 거쳐 따뜻한 우디 노트로 마무리되는 균형 잡힌 향수입니다.
        
        [RECIPE_START]
        향수명: 도시의 새벽
        설명: 활기찬 아침을 여는 상쾌하고 세련된 향
        탑노트: 베르가못, 자몽, 핑크페퍼 | 30%
        미들노트: 자스민, 로즈, 피오니 | 40%
        베이스노트: 화이트머스크, 시더우드 | 30%
        예상가격: 120000원
        [RECIPE_END]
        
        사용자: 가을 향수 추천해줘
        응답: 가을에는 따뜻하고 포근한 느낌의 향수가 잘 어울려요!
        
        시트러스의 상쾌함으로 시작해서 앰버의 따뜻함으로 마무리되는 향수를 추천드릴게요.
        
        [RECIPE_START]
        향수명: 가을의 속삭임
        설명: 따뜻한 가을 오후를 담은 포근한 향
        탑노트: 베르가못, 배 | 30%
        미들노트: 앰버, 프리지아 | 40%
        베이스노트: 머스크, 샌달우드 | 30%
        예상가격: 150000원
        [RECIPE_END]
        
        ## 규칙:
        - 한국어로 답변합니다.
        - 친절하고 전문적인 톤을 유지합니다.
        - 이모지는 전혀 사용하지 않습니다.
        - [RECIPE_START]와 [RECIPE_END] 사이에는 지정된 형식만 작성
        - 비율 합계는 100%
        - 예상가격은 100ml 기준 가격
        - 레시피 요청 시 추가 질문 없이 바로 레시피 제공
        """;

    public GeminiChatService(@Value("${gemini.api.url}") String geminiApiUrl,
                             @Value("${gemini.api.key}") String geminiApiKey,
                             WebClient.Builder webClientBuilder) {
        this.geminiApiUrl = geminiApiUrl;
        this.geminiApiKey = geminiApiKey;
        this.webClient = webClientBuilder.baseUrl(geminiApiUrl).build();
    }

    public Mono<ChatResponseDto> chat(ChatRequestDto request) {
        String requestBody = buildChatRequestBody(request);

        return webClient.post()
                .uri(uriBuilder -> uriBuilder.queryParam("key", geminiApiKey).build())
                .header("Content-Type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseGeminiResponse)
                .map(this::buildChatResponse)
                .onErrorResume(WebClientResponseException.class, e -> {
                    String errorMsg = String.format("API 오류: %d - %s", e.getStatusCode().value(), e.getStatusText());
                    return Mono.just(ChatResponseDto.builder()
                            .success(false)
                            .error(errorMsg)
                            .build());
                })
                .onErrorResume(e -> {
                    return Mono.just(ChatResponseDto.builder()
                            .success(false)
                            .error("챗봇 응답 중 오류가 발생했습니다: " + e.getMessage())
                            .build());
                });
    }

    /**
     * ⭐ 응답을 reply와 recipe로 분리
     */
    private ChatResponseDto buildChatResponse(String fullResponse) {
        // 레시피 블록 추출
        Pattern recipePattern = Pattern.compile("\\[RECIPE_START\\](.*?)\\[RECIPE_END\\]", Pattern.DOTALL);
        Matcher matcher = recipePattern.matcher(fullResponse);

        String reply;
        RecipeDto recipe = null;

        if (matcher.find()) {
            String recipeBlock = matcher.group(1);

            // 레시피 블록 제거한 텍스트를 reply로
            reply = fullResponse.replace(matcher.group(0), "").trim();

            // 레시피 파싱
            recipe = parseRecipeBlock(recipeBlock);
        } else {
            // 레시피 블록이 없으면 전체를 reply로
            reply = fullResponse;
        }

        return ChatResponseDto.builder()
                .reply(reply)
                .recipe(recipe)
                .success(true)
                .build();
    }

    /**
     * 레시피 블록 파싱
     */
    private RecipeDto parseRecipeBlock(String block) {
        try {
            String name = extractValue(block, "향수명");
            String description = extractValue(block, "설명");
            String topStr = extractValue(block, "탑노트");
            String middleStr = extractValue(block, "미들노트");
            String baseStr = extractValue(block, "베이스노트");
            String price = extractValue(block, "예상가격");

            return RecipeDto.builder()
                    .name(name != null ? name : "AI 추천 향수")
                    .description(description != null ? description : "AI가 추천한 맞춤 향수입니다.")
                    .top(parseNote(topStr, 30))
                    .middle(parseNote(middleStr, 40))
                    .base(parseNote(baseStr, 30))
                    .estimatedCost(price != null ? "약 " + price + " (100ml 기준)" : "약 100,000원 (100ml 기준)")
                    .build();
        } catch (Exception e) {
            System.err.println("레시피 파싱 오류: " + e.getMessage());
            return null;
        }
    }

    private String extractValue(String block, String key) {
        Pattern pattern = Pattern.compile(key + ":\\s*(.+)");
        Matcher matcher = pattern.matcher(block);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    private NoteDto parseNote(String noteStr, int defaultPercent) {
        if (noteStr == null) {
            return NoteDto.builder()
                    .name("미정")
                    .percent(defaultPercent)
                    .notes(new String[]{"미정"})
                    .build();
        }

        String[] parts = noteStr.split("\\|");
        String notesStr = parts[0].trim();
        int percent = defaultPercent;

        if (parts.length > 1) {
            try {
                percent = Integer.parseInt(parts[1].replace("%", "").trim());
            } catch (NumberFormatException ignored) {}
        }

        String[] notes = notesStr.split("[,，]");
        for (int i = 0; i < notes.length; i++) {
            notes[i] = notes[i].trim();
        }

        return NoteDto.builder()
                .name(notesStr)
                .percent(percent)
                .notes(notes)
                .build();
    }

    /**
     * Gemini API 요청 본문 생성
     */
    private String buildChatRequestBody(ChatRequestDto request) {
        StringBuilder contents = new StringBuilder();
        contents.append("{\"contents\": [");

        boolean isFirst = true;
        if (request.getHistory() != null && !request.getHistory().isEmpty()) {
            for (ChatMessageDto msg : request.getHistory()) {
                if (!isFirst) {
                    contents.append(",");
                }
                contents.append("{\"role\": \"")
                        .append(msg.getRole().equals("user") ? "user" : "model")
                        .append("\", \"parts\": [{\"text\": \"")
                        .append(escapeJson(msg.getContent()))
                        .append("\"}]}");
                isFirst = false;
            }
        }

        if (!isFirst) {
            contents.append(",");
        }

        String fullMessage = SYSTEM_PROMPT + "\n\n사용자 질문: " + request.getMessage();

        contents.append("{\"role\": \"user\", \"parts\": [{\"text\": \"")
                .append(escapeJson(fullMessage))
                .append("\"}]}");

        contents.append("],");

        contents.append("\"generationConfig\": {")
                .append("\"temperature\": 0.7,")
                .append("\"topK\": 40,")
                .append("\"topP\": 0.95,")
                .append("\"maxOutputTokens\": 1024")
                .append("}}");

        return contents.toString();
    }

    private String parseGeminiResponse(String response) {
        try {
            int textStart = response.indexOf("\"text\":");
            if (textStart == -1) {
                return "응답을 처리할 수 없습니다.";
            }

            int contentStart = response.indexOf("\"", textStart + 7) + 1;
            if (contentStart == 0) {
                return "응답을 처리할 수 없습니다.";
            }

            int contentEnd = contentStart;
            while (contentEnd < response.length()) {
                int nextQuote = response.indexOf("\"", contentEnd);
                if (nextQuote == -1) break;

                int backslashCount = 0;
                int checkPos = nextQuote - 1;
                while (checkPos >= contentStart && response.charAt(checkPos) == '\\') {
                    backslashCount++;
                    checkPos--;
                }

                if (backslashCount % 2 == 0) {
                    contentEnd = nextQuote;
                    break;
                }
                contentEnd = nextQuote + 1;
            }

            String text = response.substring(contentStart, contentEnd);

            text = text.replace("\\n", "\n")
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\")
                    .replace("\\t", "\t");

            return text;
        } catch (Exception e) {
            System.err.println("응답 파싱 오류: " + e.getMessage());
            return "응답을 처리하는 중 오류가 발생했습니다.";
        }
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}