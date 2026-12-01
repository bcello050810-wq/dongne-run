import { useEffect, useState } from 'react';
import { fetchRecommendations, fetchWeather } from './api.js';
import AdminPage from './AdminPage.jsx';

const sampleLocation = {
  latitude: 37.5284,
  longitude: 126.9331,
  label: '예시 위치 · 여의나루역',
};

const targetDistances = [3, 5, 10];

function CourseCard({ course }) {
  const isLoop = course.type === 'LOOP';
  const meters = course.distanceToStartMeters;
  const distance = meters < 1000 ? `${Math.round(meters)}m` : `${(meters / 1000).toFixed(1)}km`;

  return (
      <article className="course-card">
        <div className="course-heading">
          <h3>{course.name}</h3>
          <span className="course-type">{isLoop ? '순환형' : '왕복형'}</span>
        </div>
        <p className="course-meta">
          {isLoop ? '한 바퀴' : '편도'} {course.distanceMeters.toLocaleString('ko-KR')}m
          <span aria-hidden="true"> · </span>
          출발점까지 직선거리 {distance}
        </p>
        <p className="run-plan">{course.runPlan.description}</p>
        <p>{course.directions}</p>
        <a href={course.mapUrl} target="_blank" rel="noreferrer">카카오맵에서 출발점 보기 ↗</a>
      </article>
  );
}

export default function App() {
  const [view, setView] = useState(() => (window.location.hash === '#admin' ? 'admin' : 'recommend'));
  const [targetKm, setTargetKm] = useState(5);
  const [location, setLocation] = useState(sampleLocation);
  const [locating, setLocating] = useState(false);
  const [locationError, setLocationError] = useState('');
  const [recommendation, setRecommendation] = useState(null);
  const [loading, setLoading] = useState(false);
  const [requestError, setRequestError] = useState('');

  useEffect(() => {
    function syncHash() {
      setView(window.location.hash === '#admin' ? 'admin' : 'recommend');
    }
    window.addEventListener('hashchange', syncHash);
    return () => window.removeEventListener('hashchange', syncHash);
  }, []);

  function switchView(nextView) {
    window.location.hash = nextView === 'admin' ? '#admin' : '';
    setView(nextView);
  }

  function findCurrentLocation() {
    if (!navigator.geolocation) {
      setLocationError('이 브라우저에서는 현재 위치를 가져올 수 없어요. 예시 위치를 사용해 보세요.');
      return;
    }

    setLocating(true);
    setLocationError('');

    navigator.geolocation.getCurrentPosition(
        (position) => {
          setLocation({
            latitude: position.coords.latitude,
            longitude: position.coords.longitude,
            label: '내 현재 위치',
          });
          setLocating(false);
        },
        (error) => {
          setLocationError(error.code === 1
              ? '위치 권한을 허용하면 현재 위치를 사용할 수 있어요. 예시 위치로도 추천할 수 있어요.'
              : '현재 위치를 가져오지 못했어요. 다시 시도하거나 예시 위치를 사용해 보세요.');
          setLocating(false);
        },
        { timeout: 8000 }
    );
  }

  function chooseSampleLocation() {
    setLocation(sampleLocation);
    setLocationError('');
  }

  async function showRecommendations(event) {
    event.preventDefault();
    setLoading(true);
    setRequestError('');

    try {
      const [courses, weather] = await Promise.all([
        fetchRecommendations(location, targetKm),
        fetchWeather(location).catch(() => null),
      ]);
      setRecommendation({ targetKm, locationLabel: location.label, courses, weather });
    } catch (error) {
      setRecommendation(null);
      setRequestError(error.message);
    } finally {
      setLoading(false);
    }
  }

  return (
      <main className="home">
        <header className="hero">
          <div className="hero-top">
            <h1>동네런</h1>
            <nav className="hero-nav" aria-label="화면 전환">
              <button
                  type="button"
                  className={`nav-pill ${view === 'recommend' ? 'active' : ''}`}
                  onClick={() => switchView('recommend')}
              >
                코스 추천
              </button>
              <button
                  type="button"
                  className={`nav-pill ${view === 'admin' ? 'active' : ''}`}
                  onClick={() => switchView('admin')}
              >
                관리자
              </button>
            </nav>
          </div>
          <p>
            {view === 'admin'
                ? '코스 등록·수정·삭제와 최근 7일 추천 통계를 관리합니다.'
                : <>내 주변의 평지 러닝 코스를 찾고,<br />목표 거리만큼 달리는 방법을 알아보세요.</>}
          </p>
        </header>

        {view === 'admin' ? (
            <AdminPage />
        ) : (
            <>
              <form className="search-panel" onSubmit={showRecommendations}>
          <fieldset>
            <legend>추천 기준 위치</legend>
            <div className="location-actions">
              <button type="button" className="location-button" onClick={findCurrentLocation} disabled={locating}>
                {locating ? '위치 확인 중…' : '내 위치 사용'}
              </button>
              <button type="button" className="location-button" onClick={chooseSampleLocation} disabled={locating}>
                예시 위치 사용
              </button>
            </div>
            <p className="location-status" role="status">{location.label}</p>
            {locationError && <p className="location-error" role="alert">{locationError}</p>}
          </fieldset>

          <fieldset>
            <legend>목표 거리</legend>
            <div className="distance-options">
              {targetDistances.map((distance) => (
                  <label key={distance}>
                    <input
                        type="radio"
                        name="distance"
                        value={distance}
                        checked={targetKm === distance}
                        onChange={() => setTargetKm(distance)}
                    />
                    <span>{distance} km</span>
                  </label>
              ))}
            </div>
          </fieldset>

          <button type="submit" className="recommend-button" disabled={loading || locating}>
            {loading ? '추천 코스 찾는 중…' : '코스 추천'}
          </button>
          {requestError && <p className="request-error" role="alert">{requestError}</p>}
        </form>

        <div aria-live="polite">
          {recommendation && (
              <section className="results" aria-labelledby="results-title">
                <h2 id="results-title">{recommendation.targetKm}km 추천 결과</h2>
                <p className="result-note">
                  {recommendation.locationLabel} 기준으로 출발점이 가까운 순서예요.
                </p>
                {recommendation.weather?.available && (
                    <div className="weather-banner" role="status">
                      <div className="weather-main">
                        <strong>현재 날씨 · {recommendation.weather.condition}</strong>
                        <span>
                          {recommendation.weather.temperatureC}°C · 습도 {recommendation.weather.humidityPercent}% · 바람 {recommendation.weather.windSpeedKmh}km/h
                        </span>
                      </div>
                      <p className="weather-advice">{recommendation.weather.runningAdvice}</p>
                    </div>
                )}
                {recommendation.courses.length === 0
                    ? <p className="empty-result">아직 등록된 평지 코스가 없어요.</p>
                    : recommendation.courses.map((course) => <CourseCard key={course.id} course={course} />)}
              </section>
          )}
        </div>
            </>
        )}
      </main>
  );
}