<%@ include file="partials/head.jsp" %>
<body class="auth-page">
<main class="auth-shell">
    <section class="auth-story">
        <a class="brand brand-on-dark" href="${pageContext.request.contextPath}/"><span class="brand-mark">H</span><span>haven<span class="brand-light">.</span></span></a>
        <div class="story-content">
            <div class="eyebrow light-eyebrow"><span></span> A calmer kind of home</div>
            <h1>Know what you have.<br><em>Love where you live.</em></h1>
            <p>A considered space for everything you own — from the everyday essentials to the things you treasure.</p>
            <div class="story-art">
                <div class="art-sun"></div><div class="art-window"></div><div class="art-shelf shelf-one"></div><div class="art-shelf shelf-two"></div>
                <div class="art-vase"></div><div class="art-books"></div><div class="art-plant">✿</div>
            </div>
            <span class="story-caption">A little more in order. A little more at home.</span>
        </div>
        <div class="story-footer">MADE FOR THE WAY YOU LIVE</div>
    </section>
    <section class="auth-form-side">
        <div class="auth-mobile-brand"><a class="brand" href="${pageContext.request.contextPath}/"><span class="brand-mark">H</span><span>haven<span class="brand-light">.</span></span></a></div>
        <div class="auth-form-wrap">
            <div class="eyebrow"><span></span> WELCOME BACK</div>
            <h2>Make yourself<br>at home.</h2>
            <p class="auth-subtitle">Sign in to pick up right where you left off.</p>
            <c:if test="${not empty error}"><div class="form-alert"><c:out value="${error}"/></div></c:if>
            <form method="post" action="${pageContext.request.contextPath}/login" class="auth-form">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                <label for="email">Email address</label>
                <input id="email" name="email" type="email" autocomplete="email" placeholder="you@example.com" required maxlength="190" value="<c:out value='${param.email}'/>">
                <label for="password">Password</label>
                <input id="password" name="password" type="password" autocomplete="current-password" placeholder="Your password" required>
                <button class="btn-primary full-width" type="submit">Sign in <span>→</span></button>
            </form>
            <p class="auth-switch">New to Haven? <a href="${pageContext.request.contextPath}/register">Create an account</a></p>
            <div class="auth-security"><span class="security-check" aria-hidden="true">✓</span> Your inventory is private and secure.</div>
        </div>
    </section>
</main>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
