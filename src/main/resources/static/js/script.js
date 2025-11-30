document.addEventListener('DOMContentLoaded', () => {
    const eventsList = document.getElementById('eventsList');
    const addEventForm = document.getElementById('addEventForm');
    const formTitle = document.getElementById('formTitle');
    const submitButton = document.getElementById('submitButton');
    const cancelEditBtn = document.getElementById('cancelEditBtn');
    const formMessage = document.getElementById('formMessage');

    // Form fields
    const eventNameInput = document.getElementById('eventName');
    const eventDateInput = document.getElementById('eventDate');
    const eventLocationInput = document.getElementById('eventLocation');
    const eventPriceInput = document.getElementById('eventPrice');
    const eventDescriptionInput = document.getElementById('eventDescription');
    const eventImageUrlInput = document.getElementById('eventImageUrl');

    const API_BASE_URL = 'http://localhost:9090/api/events';

    let editingEventId = null; // To keep track of the event being edited

    // Function to fetch and display events
    async function fetchEvents() {
        try {
            const response = await fetch(API_BASE_URL);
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
            eventsList.innerHTML = '<p>No events available. Add one above!</p>';
            return;
        }

        eventsList.innerHTML = ''; // Clear previous events
        events.forEach(event => {
            const eventItem = document.createElement('div');
            eventItem.className = 'event-item';
            eventItem.innerHTML = `
                ${event.imageUrl ? `<img src="${event.imageUrl}" alt="${event.name}">` : ''}
                <div class="event-details">
                    <h3>${event.name}</h3>
                    <p><strong>Date:</strong> ${new Date(event.date).toLocaleString()}</p>
                    <p><strong>Location:</strong> ${event.location}</p>
                    <p><strong>Price:</strong> $${event.price ? event.price.toFixed(2) : 'N/A'}</p>
                    <p><strong>Description:</strong> ${event.description || 'No description provided.'}</p>
                    <p><strong>Status:</strong> ${event.active ? 'Active' : 'Inactive'}</p>
                </div>
                <div class="event-actions">
                    <button class="edit-btn" data-id="${event.id}">Edit</button>
                    <!-- <button class="delete-btn" data-id="${event.id}">Delete</button> -->
                </div>
            `;
            eventsList.appendChild(eventItem);
        });

        // Add event listeners for edit buttons
        document.querySelectorAll('.edit-btn').forEach(button => {
            button.addEventListener('click', handleEditClick);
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
            // Format LocalDateTime for input type="datetime-local" (YYYY-MM-DDTHH:MM)
            eventDateInput.value = eventToEdit.date.substring(0, 16);
            eventLocationInput.value = eventToEdit.location;
            eventPriceInput.value = eventToEdit.price;
            eventDescriptionInput.value = eventToEdit.description;
            eventImageUrlInput.value = eventToEdit.imageUrl;

            // Update form state for editing
            formTitle.textContent = 'Edit Event';
            submitButton.textContent = 'Update Event';
            cancelEditBtn.classList.remove('hidden');
            editingEventId = id; // Store the ID of the event being edited

            // Scroll to the form
            window.scrollTo({ top: 0, behavior: 'smooth' });

        } catch (error) {
            console.error('Error fetching event for edit:', error);
            showMessage(`Error loading event for edit: ${error.message}`, 'error');
        }
    }

    // Function to reset the form to "Add New Event" mode
    function resetForm() {
        addEventForm.reset();
        formTitle.textContent = 'Add New Event';
        submitButton.textContent = 'Add Event';
        cancelEditBtn.classList.add('hidden');
        editingEventId = null; // Clear the editing ID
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
            // active status is handled by backend on create/toggle, not directly by this form for update
        };

        let url = API_BASE_URL;
        let method = 'POST';

        if (editingEventId) {
            // If editingEventId is set, it's an update operation
            url = `${API_BASE_URL}/${editingEventId}`;
            method = 'PUT';
            // When updating, we might want to preserve the 'active' status if not explicitly changed
            // In this basic form, we're not providing a way to change 'active' status directly.
            // The backend's updateEvent logic handles this gracefully by not overwriting it if null.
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
                const errorText = await response.text(); // Get raw text for generic errors
                let errorMessage = `HTTP error! status: ${response.status}`;
                try {
                    const errorJson = JSON.parse(errorText); // Try to parse as JSON
                    errorMessage += ` - ${errorJson.message || errorJson.error || 'Unknown error'}`;
                } catch (jsonError) {
                    errorMessage += ` - ${errorText}`; // If not JSON, use raw text
                }
                throw new Error(errorMessage);
            }

            const result = await response.json(); // For POST it returns the created event, for PUT the updated one
            showMessage(editingEventId ? 'Event updated successfully!' : 'Event added successfully!', 'success');
            resetForm(); // Reset form state
            fetchEvents(); // Refresh event list
        } catch (error) {
            console.error(`Error ${editingEventId ? 'updating' : 'adding'} event:`, error);
            showMessage(`Error ${editingEventId ? 'updating' : 'adding'} event: ${error.message}`, 'error');
        }
    });

    // Handle Cancel Edit button click
    cancelEditBtn.addEventListener('click', resetForm);

    // Function to display messages
    function showMessage(msg, type) {
        formMessage.textContent = msg;
        formMessage.className = `message ${type}`;
        setTimeout(() => {
            formMessage.textContent = '';
            formMessage.className = 'message';
        }, 5000);
    }

    // Initial fetch of events when the page loads
    fetchEvents();
});