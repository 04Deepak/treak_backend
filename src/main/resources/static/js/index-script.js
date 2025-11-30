document.addEventListener('DOMContentLoaded', () => {
    const eventsList = document.getElementById('eventsList');
    const totalEventsStat = document.getElementById('totalEventsStat');
    const activeEventsStat = document.getElementById('activeEventsStat');

    // Filter Controls elements
    const filterNameInputUser = document.getElementById('filterNameInputUser');
    const filterCategorySelectUser = document.getElementById('filterCategorySelectUser');
    const filterDifficultySelectUser = document.getElementById('filterDifficultySelectUser');
    const applyFiltersButtonUser = document.getElementById('applyFiltersButtonUser');
    const clearFiltersButtonUser = document.getElementById('clearFiltersButtonUser');

    const API_BASE_URL = 'http://localhost:9090/api/events';
    const STATS_API_URL = 'http://localhost:9090/api/events/dashboard/statistics';

    // Function to fetch and display ONLY ACTIVE events with filters
    async function fetchEvents(name = '', category = '', difficulty = '') {
        let url = new URL(API_BASE_URL);
        url.searchParams.append('active', 'true'); // ALWAYS filter for active events on the user side

        if (name) url.searchParams.append('name', name);
        if (category && category !== 'All Categories') url.searchParams.append('category', category);
        if (difficulty && difficulty !== 'All Difficulties') url.searchParams.append('difficulty', difficulty);

        try {
            const response = await fetch(url.href); // Use .href here
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            const events = await response.json();
            displayEvents(events);
        } catch (error) {
            console.error('Error fetching events:', error);
            eventsList.innerHTML = `<p class="error-message">Error loading events: ${error.message}</p>`;
        }
    }

    // Function to render events in the UI (modified to include category/difficulty/duration)
    function displayEvents(events) {
        if (events.length === 0) {
            eventsList.innerHTML = '<p>No active events available at the moment. Try adjusting your filters!</p>';
            return;
        }

        eventsList.innerHTML = '';
        events.forEach(event => {
            const eventItem = document.createElement('div');
            eventItem.className = 'event-item';
            eventItem.innerHTML = `
                ${event.imageUrl ? `<img src="${event.imageUrl}" alt="${event.name}">` : ''}
                <div class="event-details">
                    <h3>${event.name}</h3>
                    <p><strong>Date:</strong> ${new Date(event.date).toLocaleString()}</p>
                    <p><strong>Location:</strong> ${event.location}</p>
                    <p><strong>Price:</strong> ₹${event.price ? event.price.toFixed(2) : 'N/A'}</p>
                    <p><strong>Category:</strong> ${event.category || 'N/A'}</p>
                    <p><strong>Difficulty:</strong> ${event.difficulty || 'N/A'}</p>
                    <p><strong>Duration:</strong> ${event.duration || 'N/A'}</p> <!-- NEW: Display Duration -->
                    <p><strong>Description:</strong> ${event.description || 'No description provided.'}</p>
                </div>
            `;
            eventsList.appendChild(eventItem);
        });
    }

    // Function to fetch and display statistics (no change needed here)
    async function fetchStatistics() {
        try {
            const response = await fetch(STATS_API_URL);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            const stats = await response.json();
            totalEventsStat.textContent = stats.totalEvents;
            activeEventsStat.textContent = stats.activeEvents;
        } catch (error) {
            console.error('Error fetching statistics:', error);
            totalEventsStat.textContent = 'N/A';
            activeEventsStat.textContent = 'N/A';
        }
    }

    // Event listener for Apply Filters button
    applyFiltersButtonUser.addEventListener('click', () => {
        const name = filterNameInputUser.value.trim();
        const category = filterCategorySelectUser.value;
        const difficulty = filterDifficultySelectUser.value;
        fetchEvents(name, category, difficulty);
    });

    // Event listener for Clear Filters button
    clearFiltersButtonUser.addEventListener('click', () => {
        filterNameInputUser.value = '';
        filterCategorySelectUser.value = ''; // Reset select to default empty option
        filterDifficultySelectUser.value = ''; // Reset select to default empty option
        fetchEvents(); // Fetch all events (without filters)
    });

    // Initial fetches when the page loads
    fetchEvents();
    fetchStatistics();
});