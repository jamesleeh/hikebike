<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Add a workout · Hike &amp; Bike</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/app.css">
</head>
<body>
    <header class="topbar">
        <a class="brand" href="${pageContext.request.contextPath}/workouts">
            <span class="brand-mark">H<span>&amp;</span>B</span>
            <span>Hike <i>&amp;</i> Bike</span>
        </a>
        <nav>
            <a href="${pageContext.request.contextPath}/workouts">Your year</a>
            <a class="nav-active" href="${pageContext.request.contextPath}/workouts/new">Add workout</a>
        </nav>
    </header>

    <main class="page narrow">
        <a class="back-link" href="${pageContext.request.contextPath}/workouts">← Back to your year</a>
        <div class="eyebrow">THE OUTDOOR LOG · 2027</div>
        <h1>Add a workout</h1>
        <p class="lede">Capture the miles, the climb, and the place you’ll remember.</p>

        <c:if test="${not empty error}">
            <div class="alert" role="alert">
                <c:out value="${error}"/>
            </div>
        </c:if>

        <form class="form-card" method="post" enctype="multipart/form-data"
              action="${pageContext.request.contextPath}/workouts/new">
            <fieldset>
                <legend>What did you do?</legend>
                <div class="type-picker">
                    <label class="type-option">
                        <input type="radio" name="type" value="Bike"
                               <c:if test="${empty form || form.type eq 'Bike'}">checked</c:if>>
                        <span class="type-icon">↗</span>
                        <span>
                            <b>Bike ride</b>
                            <small>Two wheels, open road</small>
                        </span>
                    </label>
                    <label class="type-option">
                        <input type="radio" name="type" value="Hike"
                               <c:if test="${form.type eq 'Hike'}">checked</c:if>>
                        <span class="type-icon">⌁</span>
                        <span>
                            <b>Hike</b>
                            <small>One foot after another</small>
                        </span>
                    </label>
                </div>
            </fieldset>

            <div class="form-grid">
                <label class="field">
                    Date
                    <input type="date" name="date" required
                           value="<c:out value='${not empty form ? form.date : "2027-01-01"}'/>">
                </label>
                <label class="field">
                    Location
                    <input name="location" maxlength="140" placeholder="Trail, town, or route" required
                           value="<c:out value='${form.location}'/>">
                </label>
                <label class="field">
                    Distance <span class="unit">miles</span>
                    <input type="number" name="miles" min="0" step="0.01" placeholder="0.00" required
                           value="<c:out value='${form.miles}'/>">
                </label>
                <label class="field">
                    Elevation gain <span class="unit">feet</span>
                    <input type="number" name="elevationGain" min="0" step="1" placeholder="0" required
                           value="<c:out value='${form.elevationGain}'/>">
                </label>
                <label class="field">
                    Moving time <span class="unit">minutes</span>
                    <input type="number" name="minutes" min="0" step="1" placeholder="0" required
                           value="<c:out value='${form.minutes}'/>">
                </label>
                <label class="field full">
                    Photo
                    <input type="file" name="image" accept="image/*" required>
                    <small class="hint">One image, up to 10 MB. Stored privately in your S3 bucket.</small>
                </label>
                <label class="field full">
                    Comments
                    <textarea name="comments" rows="4" maxlength="4000"
                              placeholder="How did it go?"><c:out value="${form.comments}"/></textarea>
                </label>
                <label class="field">
                    Time-Based One-Time Password
                    <input name="tbotp" maxlength="6" placeholder="000000" required
                           value="<c:out value='${form.tbotp}'/>">
                </label>
            </div>

            <div class="form-actions">
                <a class="button button-quiet" href="${pageContext.request.contextPath}/workouts">Cancel</a>
                <button class="button button-primary" type="submit">Save workout <span>↗</span></button>
            </div>
        </form>
    </main>

    <footer>Made for the miles that matter.</footer>
</body>
</html>
