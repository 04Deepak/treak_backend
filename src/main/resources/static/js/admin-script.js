document.addEventListener('DOMContentLoaded', () => {
    const eventsList = document.getElementById('eventsList');
    const addEventForm = document.getElementById('addEventForm');
    const formTitle = document.getElementById('formTitle');
    const submitButton = document.getElementById('submitButton');
    const cancelEditBtn = document.getElementById('cancelEditBtn');
    const formMessage = document.getElementById('formMessage');
    const logoutButton = document.getElementById('logoutButton');

    // Statistics elements
    const totalEventsStat = document.getElementById('totalEventsStat');
    const activeEventsStat = document.getElementById('activeEventsStat');

    // Filter Controls elements
    const filterNameInputAdmin = document.getElementById('filterNameInputAdmin');
    const filterCategorySelectAdmin = document.getElementById('filterCategorySelectAdmin');
    const filterDifficultySelectAdmin = document.getElementById('filterDifficultySelectAdmin');
    const applyFiltersButtonAdmin = document.getElementById('applyFiltersButtonAdmin');
    const clearFiltersButtonAdmin = document.getElementById('clearFiltersButtonAdmin');


    // Form fields
    const eventNameInput = document.getElementById('eventName');
    const eventDateInput = document.getElementById('eventDate');
    const eventLocationInput = document.getElementById('eventLocation');
    const eventPriceInput = document.getElementById('eventPrice');
    const eventDescriptionInput = document.getElementById('eventDescription');
    const eventImageUrlInput = document.getElementById('eventImageUrl');
    const eventCategorySelect = document.getElementById('eventCategory');
    const eventDifficultySelect = document.getElementById('eventDifficulty');
    const eventDurationInput = document.getElementById('eventDuration'); // NEW: Duration input


    const API_BASE_URL = 'http://localhost:9090/api/events';
    const STATS_API_URL = 'http://localhost:9090/api/events/dashboard/statistics';

    let editingEventId = null; // To keep track of the event being edited

    // Function to fetch and display ALL events for admin with filters
    async function fetchEvents(name = '', category = '', difficulty = '') {
        let url = new URL(API_BASE_URL);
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

    // Function to render events in the UI
    function displayEvents(events) {
        if (events.length === 0) {
            eventsList.innerHTML = '<p>No events available. Add one above or adjust filters!</p>';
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
                    <p><strong>Status:</strong> <span style="font-weight: bold; color: ${event.active ? 'green' : 'red'};">${event.active ? 'Active' : 'Inactive'}</span></p>
                </div>
                <div class="event-actions">
                    <button class="edit-btn" data-id="${event.id}">Edit</button>
                    <button class="delete-btn" data-id="${event.id}">Delete</button>
                    <button class="toggle-btn" data-id="${event.id}">
                        ${event.active ? 'Deactivate' : 'Activate'}
                    </button>
                </div>
            `;
            eventsList.appendChild(eventItem);
        });

        // Add event listeners for buttons
        document.querySelectorAll('.edit-btn').forEach(button => {
            button.addEventListener('click', handleEditClick);
        });
        document.querySelectorAll('.delete-btn').forEach(button => {
            button.addEventListener('click', handleDeleteClick);
        });
        document.querySelectorAll('.toggle-btn').forEach(button => {
            button.addEventListener('click', handleToggleActiveClick);
        });
    }

    // Function to handle Edit button click
    async function handleEditClick(e) {
        const id = e.target.dataset.id;
        try {
            const response = await fetch(`${API_BASE_URL}/${id}`);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            const eventToEdit = await response.json();

            // Populate the form with event data
            eventNameInput.value = eventToEdit.name;
            eventDateInput.value = eventToEdit.date.substring(0, 16); // Format for datetime-local
            eventLocationInput.value = eventToEdit.location;
            eventPriceInput.value = eventToEdit.price;
            eventDescriptionInput.value = eventToEdit.description;
            eventImageUrlInput.value = eventToEdit.imageUrl;
            eventCategorySelect.value = eventToEdit.category;
            eventDifficultySelect.value = eventToEdit.difficulty;
            eventDurationInput.value = eventToEdit.duration; // NEW: Populate duration


            // Update form state for editing
            formTitle.textContent = 'Edit Event';
            submitButton.textContent = 'Update Event';
            cancelEditBtn.classList.remove('hidden');
            editingEventId = id; // Store the ID of the event being edited

            window.scrollTo({ top: 0, behavior: 'smooth' }); // Scroll to the form
        } catch (error) {
            console.error('Error fetching event for edit:', error);
            showMessage(`Error loading event for edit: ${error.message}`, 'error');
        }
    }

    // Function to handle Delete button click
    async function handleDeleteClick(e) {
        const id = e.target.dataset.id;
        if (!confirm('Are you sure you want to delete this event? This action cannot be undone.')) {
            return;
        }

        try {
            const response = await fetch(`${API_BASE_URL}/${id}`, {
                method: 'DELETE'
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            showMessage('Event deleted successfully!', 'success');
            // Re-fetch with current filters
            const currentName = filterNameInputAdmin.value.trim();
            const currentCategory = filterCategorySelectAdmin.value;
            const currentDifficulty = filterDifficultySelectAdmin.value;
            fetchEvents(currentName, currentCategory, currentDifficulty);
            fetchStatistics(); // Also refresh statistics
        } catch (error) {
            console.error('Error deleting event:', error);
            showMessage(`Error deleting event: ${error.message}`, 'error');
        }
    }

    // Function to handle Toggle Active button click
    async function handleToggleActiveClick(e) {
        const id = e.target.dataset.id;
        try {
            const response = await fetch(`${API_BASE_URL}/${id}/toggle-active`, {
                method: 'PATCH'
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            const updatedEvent = await response.json();
            showMessage(`Event "${updatedEvent.name}" status toggled to ${updatedEvent.active ? 'Active' : 'Inactive'}`, 'success');
            // Re-fetch with current filters
            const currentName = filterNameInputAdmin.value.trim();
            const currentCategory = filterCategorySelectAdmin.value;
            const currentDifficulty = filterDifficultySelectAdmin.value;
            fetchEvents(currentName, currentCategory, currentDifficulty);
            fetchStatistics(); // Also refresh statistics
        } catch (error) {
            console.error('Error toggling event status:', error);
            showMessage(`Error toggling event status: ${error.message}`, 'error');
        }
    }


    // Function to reset the form to "Add New Event" mode
    function resetForm() {
        addEventForm.reset();
        formTitle.textContent = 'Add New Event';
        submitButton.textContent = 'Add Event';
        cancelEditBtn.classList.add('hidden');
        editingEventId = null; // Clear the editing ID
        eventCategorySelect.value = ''; // Reset new fields
        eventDifficultySelect.value = ''; // Reset new fields
        eventDurationInput.value = ''; // NEW: Reset duration field
    }

    // Handle form submission (Add or Update)
    addEventForm.addEventListener('submit', async (e) => {
        e.preventDefault();

        const eventData = {
            name: eventNameInput.value,
            date: eventDateInput.value,
            location: eventLocationInput.value,
            price: parseFloat(eventPriceInput.value) || 0.0,
            description: eventDescriptionInput.value,
            imageUrl: eventImageUrlInput.value,
            category: eventCategorySelect.value,
            difficulty: eventDifficultySelect.value,
            duration: eventDurationInput.value, // NEW: Include duration
        };

        // Basic client-side validation for required fields
        if (!eventData.category || eventData.category === "") {
            showMessage("Category is required!", "error");
            return;
        }
        if (!eventData.difficulty || eventData.difficulty === "") {
            showMessage("Difficulty is required!", "error");
            return;
        }
        if (!eventData.duration || eventData.duration === "") {
            showMessage("Duration is required!", "error");
            return;
        }


        let url = API_BASE_URL;
        let method = 'POST';

        if (editingEventId) {
            url = `${API_BASE_URL}/${editingEventId}`;
            method = 'PUT';
        }

        try {
            const response = await fetch(url, {
                method: method,
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(eventData)
            });

            if (!response.ok) {
                const errorText = await response.text();
                let errorMessage = `HTTP error! status: ${response.status}`;
                try {
                    const errorJson = JSON.parse(errorText);
                    errorMessage += ` - ${errorJson.message || errorJson.error || 'Unknown error'}`;
                } catch (jsonError) {
                    errorMessage += ` - ${errorText}`;
                }
                throw new Error(errorMessage);
            }

            const result = await response.json();
            showMessage(editingEventId ? 'Event updated successfully!' : 'Event added successfully!', 'success');
            resetForm();
            // Re-fetch with current filters
            const currentName = filterNameInputAdmin.value.trim();
            const currentCategory = filterCategorySelectAdmin.value;
            const currentDifficulty = filterDifficultySelectAdmin.value;
            fetchEvents(currentName, currentCategory, currentDifficulty);
            fetchStatistics(); // Also refresh statistics
        } catch (error) {
            console.error(`Error ${editingEventId ? 'updating' : 'adding'} event:`, error);
            showMessage(`Error ${editingEventId ? 'updating' : 'adding'} event: ${error.message}`, 'error');
        }
    });

    // Handle Cancel Edit button click
    cancelEditBtn.addEventListener('click', resetForm);

    // Handle Logout
    logoutButton.addEventListener('click', () => {
      window.location.href = '/logout';
    });

    // Function to display messages
    function showMessage(msg, type) {
        formMessage.textContent = msg;
        formMessage.className = `message ${type}`;
        setTimeout(() => {
            formMessage.textContent = '';
            formMessage.className = 'message';
        }, 5000);
    }

    // Function to fetch and display statistics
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
    applyFiltersButtonAdmin.addEventListener('click', () => {
        const name = filterNameInputAdmin.value.trim();
        const category = filterCategorySelectAdmin.value;
        const difficulty = filterDifficultySelectAdmin.value;
        fetchEvents(name, category, difficulty);
    });

    // Event listener for Clear Filters button
    clearFiltersButtonAdmin.addEventListener('click', () => {
        filterNameInputAdmin.value = '';
        filterCategorySelectAdmin.value = '';
        filterDifficultySelectAdmin.value = '';
        fetchEvents(); // Fetch all events (without filters)
    });

    // Initial fetches when the page loads
    fetchEvents();
    fetchStatistics();
});