package com.boogle.app.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoverPromptBuilderTest {
    @Test
    void buildsOriginalPromptForScienceFiction() {
        String result = CoverPromptBuilder.build("달의 서점", "이별", "달에서 서점을 운영하는 이야기", "소설/시", "SF");

        assertEquals("""
                [역할]
                너는 책의 성격에 맞는 화풍을 골라 표지를 그리는 북커버 일러스트레이터야.

                [책 정보]
                제목: 달의 서점
                저자: 이별
                구분: 소설/시
                장르: SF
                내용: 달에서 서점을 운영하는 이야기

                [화풍]
                미래적인 디지털 아트, 네온과 금속 질감

                [분위기]
                이야기에 빠져들게 하는 서정적이고 감성적인 분위기

                [지침]
                1. 그림체는 [화풍]을 따르고, 톤과 색감은 [분위기]에 맞춰 세로형 책 표지를 그려줘.
                2. 장면, 소재, 색감은 [책 정보]의 구분, 장르, 내용에 어울리게 정하고, 정보에 없는 요소는 지어내지 마.
                3. 그림이 표지의 중심이 되도록 구성하고, 여백을 충분히 남겨 정돈된 느낌을 줘.
                4. 글자는 넣어도 되지만 책 제목과 저자 이름 정도만, 각각 한 번씩 작고 깔끔하게 넣어줘.
                5. 같은 문구를 반복하거나, 광고 문구, 홍보 배지, 스티커, 로고, 워터마크, 과한 장식 글씨처럼 광고나 스팸으로 보이는 요소는 넣지 마.""", result);
    }

    @Test
    void ignoresGenreFromAnotherCategoryButKeepsCategoryMood() {
        String result = CoverPromptBuilder.build("제목", "", "내용", "에세이", "SF");

        assertFalse(result.contains("장르: SF"));
        assertTrue(result.contains("[화풍]\n책 내용과 분위기에 가장 잘 어울리는 화풍을 직접 골라서 작업해."));
        assertTrue(result.contains("[분위기]\n따뜻하고 개인적인 분위기, 부드럽고 차분한 색감"));
    }

    @Test
    void treatsUnknownCategoryLikeOmittedOptionalFields() {
        String result = CoverPromptBuilder.build("제목", null, "내용", "미분류", "SF");

        assertEquals(CoverPromptBuilder.build("제목", "", "내용", null, null), result);
        assertTrue(result.contains("저자: \n내용: 내용"));
        assertFalse(result.contains("[분위기]"));
        assertTrue(result.contains("1. [화풍]에 맞춰 세로형 책 표지를 그려줘."));
    }
}
