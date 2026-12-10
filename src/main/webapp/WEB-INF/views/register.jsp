<%@ include file="partials/head.jsp" %>
<body class="auth-page">
<main class="auth-shell">
    <section class="auth-story">
        <a class="brand brand-on-dark" href="${pageContext.request.contextPath}/"><span class="brand-mark">H</span><span>haven<span class="brand-light">.</span></span></a>
        <div class="story-content">
            <div class="eyebrow light-eyebrow"><span></span> YOUR HOME, IN GOOD HANDS</div>
            <h1>Less searching.<br><em>More settling in.</em></h1>
            <p>Keep track of the things that make your house a home. Thoughtfully, all in one place.</p>
            <div class="story-art"><div class="art-sun"></div><div class="art-window"></div><div class="art-shelf shelf-one"></div><div class="art-shelf shelf-two"></div><div class="art-vase"></div><div class="art-books"></div><div class="art-plant">✿</div></div>
            <span class="story-caption">Your own little corner of the internet.</span>
        </div>
        <div class="story-footer">MADE FOR THE WAY YOU LIVE</div>
    </section>
    <section class="auth-form-side">
        <div class="auth-mobile-brand"><a class="brand" href="${pageContext.request.contextPath}/"><span class="brand-mark">H</span><span>haven<span class="brand-light">.</span></span></a></div>
        <div class="auth-form-wrap">
            <div class="eyebrow"><span></span> GET STARTED</div>
            <h2>A home for<br>everything.</h2>
            <p class="auth-subtitle">Create your free account. Make yourself at home.</p>
            <c:if test="${not empty error}"><div class="form-alert"><c:out value="${error}"/></div></c:if>
            <form method="post" action="${pageContext.request.contextPath}/register" class="auth-form">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                <label for="fullName">Your name</label>
                <input id="fullName" name="fullName" type="text" autocomplete="name" placeholder="How should we call you?" required maxlength="120" value="<c:out value='${param.fullName}'/>">
                <label for="email">Email address</label>
                <input id="email" name="email" type="email" autocomplete="email" placeholder="you@example.com" required maxlength="190" value="<c:out value='${param.email}'/>">
                <label for="password">Create a password</label>
                <input id="password" name="password" type="password" autocomplete="new-password" placeholder="At least 8 characters" required minlength="8" maxlength="72">
                <button class="btn-primary full-width" type="submit">Create your account <span>→</span></button>
            </form>
            <p class="auth-switch">Already have an account? <a href="${pageContext.request.contextPath}/login">Sign in</a></p>
            <div class="auth-security"><span class="security-check" aria-hidden="true">✓</span> Your inventory is private and secure.</div>
        </div>
    </section>
</main>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
