import { useEffect, useState } from 'react';
import {
  createCourse,
  deleteCourse,
  fetchAdminStats,
  fetchCourses,
  updateCourse,
} from './api.js';

const ADMIN_KEY_STORAGE = 'dongnerun_admin_key';

const emptyForm = {
  name: '',
  type: 'LOOP',
  startLatitude: '',
  startLongitude: '',
  distanceMeters: '',
  flat: true,
  flatEvidence: '',
  directions: '',
};

function toFormState(course) {
  return {
    name: course.name,
    type: course.type,
    startLatitude: String(course.startLatitude),
    startLongitude: String(course.startLongitude),
    distanceMeters: String(course.distanceMeters),
    flat: Boolean(course.flat),
    flatEvidence: course.flatEvidence,
    directions: course.directions,
  };
}

function toPayload(form) {
  return {
    name: form.name.trim(),
    type: form.type,
    startLatitude: Number(form.startLatitude),
    startLongitude: Number(form.startLongitude),
    distanceMeters: Number(form.distanceMeters),
    flat: Boolean(form.flat),
    flatEvidence: form.flatEvidence.trim(),
    directions: form.directions.trim(),
  };
}

function StatsPanel({ stats, loading, onRefresh }) {
  const dailyMax = Math.max(1, ...stats.dailyRequests.map((item) => item.count));
  const targetMax = Math.max(1, ...stats.targetKmCounts.map((item) => item.count));

  return (
      <section className="admin-section" aria-label="추천 통계 차트">
        <div className="admin-section-header">
          <h2>추천 통계 차트</h2>
          <button type="button" className="location-button" onClick={onRefresh} disabled={loading}>
            {loading ? '불러오는 중…' : '새로고침'}
          </button>
        </div>

        <div className="kpi-grid">
          <div className="kpi-card">
            <span className="kpi-label">전체 코스</span>
            <strong className="kpi-value">{stats.totalCourses}</strong>
          </div>
          <div className="kpi-card">
            <span className="kpi-label">평지 코스</span>
            <strong className="kpi-value">{stats.flatCourses}</strong>
          </div>
          <div className="kpi-card">
            <span className="kpi-label">순환형 (LOOP)</span>
            <strong className="kpi-value">{stats.loopCourses}</strong>
          </div>
          <div className="kpi-card">
            <span className="kpi-label">왕복형 (OUT_AND_BACK)</span>
            <strong className="kpi-value">{stats.outAndBackCourses}</strong>
          </div>
        </div>

        <div className="chart-card">
          <h3>최근 7일 추천 요청 수</h3>
          <div className="bar-chart" role="img" aria-label="최근 7일 일별 추천 요청 수">
            {stats.dailyRequests.map((item) => {
              const heightPct = item.count === 0 ? 4 : Math.max(12, Math.round((item.count / dailyMax) * 100));
              return (
                  <div className="bar-col" key={item.date}>
                    <span className="bar-count">{item.count}</span>
                    <div className="bar-track">
                      <div className="bar-fill" style={{ height: `${heightPct}%` }} />
                    </div>
                    <span className="bar-label">{item.date.slice(5)}</span>
                  </div>
              );
            })}
          </div>
        </div>

        <div className="chart-card">
          <h3>최근 7일 목표 거리별 요청</h3>
          {stats.targetKmCounts.length === 0 ? (
              <p className="empty-result">최근 7일간 추천 요청 기록이 아직 없어요.</p>
          ) : (
              <div className="hbar-list">
                {stats.targetKmCounts.map((item) => {
                  const widthPct = Math.max(8, Math.round((item.count / targetMax) * 100));
                  return (
                      <div className="hbar-row" key={item.targetKm}>
                        <span className="hbar-label">{item.targetKm} km</span>
                        <div className="hbar-track">
                          <div className="hbar-fill" style={{ width: `${widthPct}%` }} />
                        </div>
                        <span className="hbar-count">{item.count}회</span>
                      </div>
                  );
                })}
              </div>
          )}
        </div>
      </section>
  );
}

export default function AdminPage() {
  const [adminKeyInput, setAdminKeyInput] = useState(() => sessionStorage.getItem(ADMIN_KEY_STORAGE) ?? '');
  const [adminKey, setAdminKey] = useState(() => sessionStorage.getItem(ADMIN_KEY_STORAGE) ?? '');
  const [authenticated, setAuthenticated] = useState(false);
  const [authError, setAuthError] = useState('');
  const [loading, setLoading] = useState(false);

  const [tab, setTab] = useState('courses');
  const [courses, setCourses] = useState([]);
  const [stats, setStats] = useState(null);

  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [saving, setSaving] = useState(false);
  const [feedback, setFeedback] = useState({ type: '', text: '' });

  async function loadAdminData(keyToUse) {
    setLoading(true);
    setAuthError('');
    try {
      const [statsData, coursesData] = await Promise.all([
        fetchAdminStats(keyToUse),
        fetchCourses(),
      ]);
      setStats(statsData);
      setCourses(coursesData);
      setAdminKey(keyToUse);
      setAuthenticated(true);
      sessionStorage.setItem(ADMIN_KEY_STORAGE, keyToUse);
    } catch (error) {
      setAuthenticated(false);
      setAuthError(error.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    const savedKey = sessionStorage.getItem(ADMIN_KEY_STORAGE);
    if (savedKey) {
      loadAdminData(savedKey);
    }
  }, []);

  function handleAuthSubmit(event) {
    event.preventDefault();
    const trimmed = adminKeyInput.trim();
    if (!trimmed) {
      setAuthError('관리자 키를 입력해 주세요.');
      return;
    }
    loadAdminData(trimmed);
  }

  function handleLogout() {
    sessionStorage.removeItem(ADMIN_KEY_STORAGE);
    setAdminKey('');
    setAdminKeyInput('');
    setAuthenticated(false);
    setStats(null);
    setCourses([]);
    setEditingId(null);
    setForm(emptyForm);
    setFeedback({ type: '', text: '' });
  }

  function fillCurrentLocation() {
    if (!navigator.geolocation) {
      setFeedback({ type: 'error', text: '이 브라우저에서는 위치 정보를 가져올 수 없어요.' });
      return;
    }
    navigator.geolocation.getCurrentPosition(
        (pos) => {
          setForm((prev) => ({
            ...prev,
            startLatitude: pos.coords.latitude.toFixed(6),
            startLongitude: pos.coords.longitude.toFixed(6),
          }));
        },
        () => {
          setFeedback({ type: 'error', text: '현재 위치를 가져오지 못했어요. 직접 위도·경도를 입력해 주세요.' });
        },
        { timeout: 8000 }
    );
  }

  async function handleFormSubmit(event) {
    event.preventDefault();
    setSaving(true);
    setFeedback({ type: '', text: '' });
    try {
      const payload = toPayload(form);
      if (editingId === null) {
        await createCourse(adminKey, payload);
        setFeedback({ type: 'success', text: '새 코스를 등록했어요.' });
      } else {
        await updateCourse(adminKey, editingId, payload);
        setFeedback({ type: 'success', text: '코스 정보를 수정했어요.' });
      }
      setEditingId(null);
      setForm(emptyForm);
      await loadAdminData(adminKey);
    } catch (error) {
      setFeedback({ type: 'error', text: error.message });
    } finally {
      setSaving(false);
    }
  }

  function startEdit(course) {
    setEditingId(course.id);
    setForm(toFormState(course));
    setFeedback({ type: '', text: '' });
    setTab('courses');
  }

  function cancelEdit() {
    setEditingId(null);
    setForm(emptyForm);
    setFeedback({ type: '', text: '' });
  }

  async function handleDelete(course) {
    if (!window.confirm(`'${course.name}' 코스를 삭제할까요?`)) {
      return;
    }
    setFeedback({ type: '', text: '' });
    try {
      await deleteCourse(adminKey, course.id);
      if (editingId === course.id) {
        setEditingId(null);
        setForm(emptyForm);
      }
      setFeedback({ type: 'success', text: `'${course.name}' 코스를 삭제했어요.` });
      await loadAdminData(adminKey);
    } catch (error) {
      setFeedback({ type: 'error', text: error.message });
    }
  }

  return (
      <section className="search-panel" aria-label="관리자 페이지">
        <form className="admin-auth-bar" onSubmit={handleAuthSubmit}>
          <div className="admin-auth-field">
            <label htmlFor="admin-key-input">관리자 키 (X-Admin-Key)</label>
            <input
                id="admin-key-input"
                type="password"
                value={adminKeyInput}
                onChange={(e) => setAdminKeyInput(e.target.value)}
                placeholder="로컬 기본값: local-admin-key"
                disabled={loading}
            />
          </div>
          <div className="admin-auth-actions">
            <button type="submit" className="location-button" disabled={loading}>
              {loading ? '확인 중…' : authenticated ? '키 재확인' : '인증 확인'}
            </button>
            {authenticated && (
                <button type="button" className="location-button" onClick={handleLogout}>
                  로그아웃
                </button>
            )}
          </div>
        </form>
        {authError && <p className="request-error" role="alert">{authError}</p>}

        {authenticated && (
            <>
              <div className="admin-tabs" role="tablist" aria-label="관리자 메뉴">
                <button
                    type="button"
                    role="tab"
                    aria-selected={tab === 'courses'}
                    className={`admin-tab ${tab === 'courses' ? 'active' : ''}`}
                    onClick={() => setTab('courses')}
                >
                  코스 관리 ({courses.length})
                </button>
                <button
                    type="button"
                    role="tab"
                    aria-selected={tab === 'stats'}
                    className={`admin-tab ${tab === 'stats' ? 'active' : ''}`}
                    onClick={() => setTab('stats')}
                >
                  통계 차트
                </button>
              </div>

              {tab === 'courses' ? (
                  <div className="admin-section">
                    <form className="admin-form" onSubmit={handleFormSubmit}>
                      <div className="admin-section-header">
                        <h2>{editingId === null ? '새 코스 등록' : `코스 수정 (#${editingId})`}</h2>
                        {editingId !== null && (
                            <button type="button" className="location-button" onClick={cancelEdit}>
                              수정 취소
                            </button>
                        )}
                      </div>

                      <div className="form-grid">
                        <div className="form-field form-full">
                          <label htmlFor="course-name">코스 이름</label>
                          <input
                              id="course-name"
                              type="text"
                              required
                              maxLength={255}
                              value={form.name}
                              onChange={(e) => setForm({ ...form, name: e.target.value })}
                              placeholder="예: 여의도 공원 1바퀴"
                          />
                        </div>

                        <div className="form-field">
                          <label htmlFor="course-type">코스 유형</label>
                          <select
                              id="course-type"
                              value={form.type}
                              onChange={(e) => setForm({ ...form, type: e.target.value })}
                          >
                            <option value="LOOP">순환형 (LOOP)</option>
                            <option value="OUT_AND_BACK">왕복형 (OUT_AND_BACK)</option>
                          </select>
                        </div>

                        <div className="form-field">
                          <label htmlFor="course-distance">기준 거리 (m)</label>
                          <input
                              id="course-distance"
                              type="number"
                              required
                              min={1}
                              value={form.distanceMeters}
                              onChange={(e) => setForm({ ...form, distanceMeters: e.target.value })}
                              placeholder="순환형 1바퀴 / 왕복형 편도"
                          />
                        </div>

                        <div className="form-field">
                          <label htmlFor="course-lat">출발 위도</label>
                          <input
                              id="course-lat"
                              type="number"
                              step="any"
                              required
                              min={-90}
                              max={90}
                              value={form.startLatitude}
                              onChange={(e) => setForm({ ...form, startLatitude: e.target.value })}
                              placeholder="37.5252"
                          />
                        </div>

                        <div className="form-field">
                          <label htmlFor="course-lng">출발 경도</label>
                          <input
                              id="course-lng"
                              type="number"
                              step="any"
                              required
                              min={-180}
                              max={180}
                              value={form.startLongitude}
                              onChange={(e) => setForm({ ...form, startLongitude: e.target.value })}
                              placeholder="126.9295"
                          />
                        </div>

                        <div className="form-field form-full form-inline">
                          <label className="checkbox-label">
                            <input
                                type="checkbox"
                                checked={form.flat}
                                onChange={(e) => setForm({ ...form, flat: e.target.checked })}
                            />
                            <span>평지로 확인된 코스</span>
                          </label>
                          <button type="button" className="location-button" onClick={fillCurrentLocation}>
                            현재 위치 좌표 채우기
                          </button>
                        </div>

                        <div className="form-field form-full">
                          <label htmlFor="course-flat-evidence">평지 판단 근거</label>
                          <input
                              id="course-flat-evidence"
                              type="text"
                              required
                              maxLength={255}
                              value={form.flatEvidence}
                              onChange={(e) => setForm({ ...form, flatEvidence: e.target.value })}
                              placeholder="예: 현장 답사 확인 — 전 구간 경사 없음"
                          />
                        </div>

                        <div className="form-field form-full">
                          <label htmlFor="course-directions">출발·진행 안내</label>
                          <input
                              id="course-directions"
                              type="text"
                              required
                              maxLength={255}
                              value={form.directions}
                              onChange={(e) => setForm({ ...form, directions: e.target.value })}
                              placeholder="예: 출발선 기준 시계 방향으로 달려요."
                          />
                        </div>
                      </div>

                      <button type="submit" className="recommend-button" disabled={saving}>
                        {saving ? '저장 중…' : editingId === null ? '코스 등록하기' : '코스 수정 저장'}
                      </button>

                      {feedback.text && (
                          <p
                              className={feedback.type === 'error' ? 'request-error' : 'request-success'}
                              role="status"
                          >
                            {feedback.text}
                          </p>
                      )}
                    </form>

                    <div className="admin-list">
                      <h3>등록된 코스 목록</h3>
                      {courses.length === 0 ? (
                          <p className="empty-result">등록된 코스가 없어요.</p>
                      ) : (
                          courses.map((course) => (
                              <article className="admin-course-row" key={course.id}>
                                <div className="admin-course-info">
                                  <div className="course-heading">
                                    <strong>{course.name}</strong>
                                    <span className="course-type">
                                      {course.type === 'LOOP' ? '순환형' : '왕복형'}
                                    </span>
                                    {!course.flat && <span className="badge-nonflat">비평지</span>}
                                  </div>
                                  <p className="course-meta">
                                    {course.distanceMeters.toLocaleString('ko-KR')}m · ({course.startLatitude}, {course.startLongitude})
                                  </p>
                                  <p className="admin-course-desc">{course.directions}</p>
                                </div>
                                <div className="admin-course-actions">
                                  <button type="button" className="location-button" onClick={() => startEdit(course)}>
                                    수정
                                  </button>
                                  <button type="button" className="danger-button" onClick={() => handleDelete(course)}>
                                    삭제
                                  </button>
                                </div>
                              </article>
                          ))
                      )}
                    </div>
                  </div>
              ) : (
                  stats && (
                      <StatsPanel
                          stats={stats}
                          loading={loading}
                          onRefresh={() => loadAdminData(adminKey)}
                      />
                  )
              )}
            </>
        )}
      </section>
  );
}
