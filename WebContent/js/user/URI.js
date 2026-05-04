function getURI() {
    // Dynamically resolves the API base URL.
    // Works for local dev (/LetsGo/ context) and production Docker (ROOT context).
    var origin = window.location.origin;
    var contextPath = window.location.pathname.split('#')[0].replace(/\/index\.html.*$/, '').replace(/\/$/, '');
    return origin + contextPath + '/api/';
}