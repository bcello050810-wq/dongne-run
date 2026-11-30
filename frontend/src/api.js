// 백엔드 API 호출을 한곳에 모은다.

/**
 * 추천 API를 호출한다.
 * 실패하면 서버가 보낸 에러 메시지(ApiError.message)를 담아 Error를 던진다.
 */
export async function fetchRecommendations(location, targetKm) {
    const params = new URLSearchParams({
        lat: location.latitude,
        lng: location.longitude,
        targetKm,
    });

    let response;
    try {
        response = await fetch(`/api/courses/recommend?${params}`);
    } catch {
        throw new Error('서버에 연결할 수 없어요. 잠시 후 다시 시도해 주세요.');
    }

    if (!response.ok) {
        // 우리 서버의 에러는 {"status","error","message"} JSON으로 온다. JSON이 아니면 서버가 꺼져 있는 경우가 많다.
        const error = await response.json().catch(() => null);
        throw new Error(error?.message ?? '서버에 연결할 수 없어요. 잠시 후 다시 시도해 주세요.');
    }

    return response.json();
}