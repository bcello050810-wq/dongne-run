// 백엔드 API 호출을 한곳에 모은다.

async function requestJson(url, options = {}) {
    let response;
    try {
        response = await fetch(url, options);
    } catch {
        throw new Error('서버에 연결할 수 없어요. 잠시 후 다시 시도해 주세요.');
    }

    if (response.status === 204) {
        return null;
    }

    if (!response.ok) {
        // 우리 서버의 에러는 {"status","error","message"} JSON으로 온다. JSON이 아니면 서버가 꺼져 있는 경우가 많다.
        const error = await response.json().catch(() => null);
        throw new Error(error?.message ?? '요청 처리에 실패했어요. 잠시 후 다시 시도해 주세요.');
    }

    return response.json();
}

function adminHeaders(adminKey, withJsonBody = false) {
    const headers = { 'X-Admin-Key': adminKey };
    if (withJsonBody) {
        headers['Content-Type'] = 'application/json';
    }
    return headers;
}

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
    return requestJson(`/api/courses/recommend?${params}`);
}

export async function fetchWeather(location) {
    const params = new URLSearchParams({
        lat: location.latitude,
        lng: location.longitude,
    });
    return requestJson(`/api/weather?${params}`);
}

export async function fetchCourses() {
    return requestJson('/api/courses');
}

export async function createCourse(adminKey, payload) {
    return requestJson('/api/admin/courses', {
        method: 'POST',
        headers: adminHeaders(adminKey, true),
        body: JSON.stringify(payload),
    });
}

export async function updateCourse(adminKey, id, payload) {
    return requestJson(`/api/admin/courses/${id}`, {
        method: 'PUT',
        headers: adminHeaders(adminKey, true),
        body: JSON.stringify(payload),
    });
}

export async function deleteCourse(adminKey, id) {
    return requestJson(`/api/admin/courses/${id}`, {
        method: 'DELETE',
        headers: adminHeaders(adminKey),
    });
}

export async function fetchAdminStats(adminKey) {
    return requestJson('/api/admin/stats', {
        headers: adminHeaders(adminKey),
    });
}
