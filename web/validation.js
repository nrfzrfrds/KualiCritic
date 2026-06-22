/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

/* ============================================================
 KualiCritic - validation.js
 JavaScript handles client-side input validation only.
 Server-side validation in the Servlets is the source of truth;
 this just gives the student instant feedback before submit.
 ============================================================ */

function showFieldError(input, message) {
    clearFieldError(input);
    var err = document.createElement('div');
    err.className = 'field-error';
    err.style.display = 'block';
    err.textContent = message;
    err.setAttribute('data-generated', 'true');
    input.insertAdjacentElement('afterend', err);
    input.style.borderColor = '#c0392b';
}

function clearFieldError(input) {
    input.style.borderColor = '';
    var next = input.nextElementSibling;
    if (next && next.classList.contains('field-error') && next.getAttribute('data-generated') === 'true') {
        next.remove();
    }
}

function isEmpty(value) {
    return !value || value.trim().length === 0;
}

/* ---------- Registration form ---------- */
function validateRegisterForm(form) {
    var valid = true;
    var fullName = form.querySelector('[name=fullName]');
    var studentId = form.querySelector('[name=studentId]');
    var email = form.querySelector('[name=email]');
    var password = form.querySelector('[name=password]');

    [fullName, studentId, email, password].forEach(function (f) {
        clearFieldError(f);
    });

    if (isEmpty(fullName.value)) {
        showFieldError(fullName, 'Full name is required.');
        valid = false;
    }
    if (isEmpty(studentId.value)) {
        showFieldError(studentId, 'Student ID is required.');
        valid = false;
    }
    if (isEmpty(email.value)) {
        showFieldError(email, 'Email is required.');
        valid = false;
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value.trim())) {
        showFieldError(email, 'Enter a valid email address.');
        valid = false;
    }
    if (isEmpty(password.value)) {
        showFieldError(password, 'Password is required.');
        valid = false;
    } else if (password.value.length < 6) {
        showFieldError(password, 'Password must be at least 6 characters.');
        valid = false;
    }
    return valid;
}

/* ---------- Login form ---------- */
function validateLoginForm(form) {
    var valid = true;
    var email = form.querySelector('[name=email]');
    var password = form.querySelector('[name=password]');
    [email, password].forEach(function (f) {
        clearFieldError(f);
    });

    if (isEmpty(email.value)) {
        showFieldError(email, 'Email is required.');
        valid = false;
    }
    if (isEmpty(password.value)) {
        showFieldError(password, 'Password is required.');
        valid = false;
    }
    return valid;
}

/* ---------- Stall form ---------- */
function validateStallForm(form) {
    var valid = true;
    var fields = ['stallName', 'location', 'category', 'operatingHours'];
    fields.forEach(function (name) {
        var f = form.querySelector('[name=' + name + ']');
        clearFieldError(f);
        if (isEmpty(f.value)) {
            showFieldError(f, 'This field is required.');
            valid = false;
        }
    });
    return valid;
}

/* ---------- Menu item form ---------- */
function validateMenuForm(form) {
    var valid = true;
    var stallId = form.querySelector('[name=stallId]');
    var itemName = form.querySelector('[name=itemName]');
    var price = form.querySelector('[name=price]');
    var category = form.querySelector('[name=category]');

    [stallId, itemName, price, category].forEach(function (f) {
        clearFieldError(f);
    });

    if (isEmpty(stallId.value)) {
        showFieldError(stallId, 'Please select a stall.');
        valid = false;
    }
    if (isEmpty(itemName.value)) {
        showFieldError(itemName, 'Item name is required.');
        valid = false;
    }
    if (isEmpty(category.value)) {
        showFieldError(category, 'Category is required.');
        valid = false;
    }

    if (isEmpty(price.value)) {
        showFieldError(price, 'Price is required.');
        valid = false;
    } else if (isNaN(price.value) || parseFloat(price.value) < 0) {
        showFieldError(price, 'Price must be a valid, non-negative number.');
        valid = false;
    }
    return valid;
}

/* ---------- Review form ---------- */
function validateReviewForm(form) {
    var valid = true;
    var stallId = form.querySelector('[name=stallId]');
    var rating = form.querySelector('[name=rating]');
    var reviewText = form.querySelector('[name=reviewText]');

    clearFieldError(stallId);
    clearFieldError(reviewText);
    var ratingError = form.querySelector('.rating-error');
    if (ratingError) {
        ratingError.style.display = 'none';
    }

    if (stallId && isEmpty(stallId.value)) {
        showFieldError(stallId, 'Please select a stall.');
        valid = false;
    }
    if (isEmpty(rating.value)) {
        if (ratingError) {
            ratingError.style.display = 'block';
        }
        valid = false;
    }
    if (isEmpty(reviewText.value)) {
        showFieldError(reviewText, 'Review text cannot be empty.');
        valid = false;
    }
    return valid;
}

/* ---------- Star rating widget ---------- */
function initStarRating(containerId, hiddenInputId) {
    var container = document.getElementById(containerId);
    var hiddenInput = document.getElementById(hiddenInputId);
    if (!container || !hiddenInput) {
        return;
    }

    var stars = container.querySelectorAll('span');
    function paint(value) {
        stars.forEach(function (s) {
            var v = parseInt(s.getAttribute('data-value'), 10);
            s.classList.toggle('selected', v <= value);
            s.textContent = v <= value ? '\u2605' : '\u2606';
        });
    }
    stars.forEach(function (s) {
        s.addEventListener('click', function () {
            var v = parseInt(s.getAttribute('data-value'), 10);
            hiddenInput.value = v;
            paint(v);
        });
    });
    paint(parseInt(hiddenInput.value || '0', 10));
}

/* ---------- Confirm before destructive delete actions ---------- */
function confirmDelete(message) {
    return window.confirm(message || 'Are you sure you want to delete this item?');
}

/* Wire up any form carrying data-validate="name" on page load */
document.addEventListener('DOMContentLoaded', function () {
    var validators = {
        register: validateRegisterForm,
        login: validateLoginForm,
        stall: validateStallForm,
        menu: validateMenuForm,
        review: validateReviewForm
    };
    document.querySelectorAll('form[data-validate]').forEach(function (form) {
        var key = form.getAttribute('data-validate');
        var fn = validators[key];
        if (!fn) {
            return;
        }
        form.addEventListener('submit', function (e) {
            if (!fn(form)) {
                e.preventDefault();
            }
        });
    });
});