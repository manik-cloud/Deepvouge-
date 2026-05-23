const cityInput = document.getElementById('cityInput');
const searchButton = document.getElementById('searchButton');
const statusEl = document.getElementById('status');
const dashboard = document.getElementById('dashboard');
const cityTitle = document.getElementById('cityTitle');
const citySummary = document.getElementById('citySummary');
const highlights = document.getElementById('highlights');
const itinerary = document.getElementById('itinerary');

const citySamples = {
  tokyo: {
    title: 'Tokyo, Japan',
    summary: 'Hyper-modern districts, historic neighborhoods, and world-class food.',
    highlights: ['Shibuya skyline and nightlife', 'Senso-ji and Asakusa', 'Tsukiji food experiences'],
    itinerary: ['Explore Asakusa + Ueno museums', 'Visit Harajuku, Meiji Shrine, and Shibuya', 'Day trip to Odaiba or Nikko']
  },
  paris: {
    title: 'Paris, France',
    summary: 'Historic architecture, riverside culture, and iconic art collections.',
    highlights: ['Louvre and Musée d’Orsay', 'Montmartre viewpoints', 'Seine river walks'],
    itinerary: ['Île de la Cité and Latin Quarter', 'Louvre + Tuileries + Champs-Élysées', 'Montmartre + local markets']
  }
};

function renderCityData(data) {
  cityTitle.textContent = data.title;
  citySummary.textContent = data.summary;
  highlights.innerHTML = '';
  itinerary.innerHTML = '';
  data.highlights.forEach(item => {
    const li = document.createElement('li');
    li.textContent = item;
    highlights.appendChild(li);
  });
  data.itinerary.forEach(item => {
    const li = document.createElement('li');
    li.textContent = item;
    itinerary.appendChild(li);
  });
  dashboard.classList.remove('hidden');
}

function searchCity() {
  const query = cityInput.value.trim();
  if (!query) {
    statusEl.textContent = 'Please enter a city name.';
    return;
  }

  statusEl.textContent = `Scanning intelligence for ${query}...`;

  setTimeout(() => {
    const sample = citySamples[query.toLowerCase()] || {
      title: query,
      summary: 'Custom city profile generated in web demo mode.',
      highlights: ['Landmark discovery', 'Neighborhood recommendations', 'Local food suggestions'],
      itinerary: ['Morning: landmarks', 'Afternoon: museums and neighborhoods', 'Evening: dining and views']
    };
    renderCityData(sample);
    statusEl.textContent = `Analysis complete for ${query}.`;
  }, 700);
}

searchButton.addEventListener('click', searchCity);
cityInput.addEventListener('keydown', (event) => {
  if (event.key === 'Enter') searchCity();
});
