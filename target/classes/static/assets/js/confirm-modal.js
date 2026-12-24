(function () {
    "use strict";

    // Guard against duplicate initialization if a page includes this script more than once.
    if (window.__skillbridgeConfirmModalReady) return;
    window.__skillbridgeConfirmModalReady = true;

    function createConfirmModal() {
        let modal = document.getElementById("confirmModal");
        if (modal) return modal;

        modal = document.createElement("div");
        modal.id = "confirmModal";
        modal.className = "confirm-modal is-hidden";
        modal.setAttribute("role", "dialog");
        modal.setAttribute("aria-modal", "true");
        modal.setAttribute("aria-labelledby", "confirmTitle");
        modal.innerHTML =
            '<div class="confirm-backdrop" data-confirm-cancel></div>' +
            '<div class="confirm-dialog">' +
            '  <div class="confirm-icon" aria-hidden="true">' +
            '    <i class="fa-solid fa-paper-plane"></i>' +
            '  </div>' +
            '  <h2 id="confirmTitle">Please confirm</h2>' +
            '  <p id="confirmMessage">Are you sure you want to continue?</p>' +
            '  <div class="confirm-actions">' +
            '    <button type="button" class="confirm-cancel" data-confirm-cancel>Cancel</button>' +
            '    <button type="button" class="confirm-submit" id="confirmSubmit">Confirm</button>' +
            '  </div>' +
            '</div>';
        document.body.appendChild(modal);
        return modal;
    }

    function createResumeWarningModal() {
        let modal = document.getElementById("resumeWarningModal");
        if (modal) return modal;

        modal = document.createElement("div");
        modal.id = "resumeWarningModal";
        modal.className = "confirm-modal is-hidden";
        modal.setAttribute("role", "alertdialog");
        modal.setAttribute("aria-modal", "true");
        modal.setAttribute("aria-labelledby", "resumeWarningTitle");
        modal.innerHTML =
            '<div class="confirm-backdrop" data-resume-cancel></div>' +
            '<div class="confirm-dialog confirm-dialog-warning">' +
            '  <div class="confirm-icon confirm-icon-warning" aria-hidden="true">' +
            '    <i class="fa-solid fa-triangle-exclamation"></i>' +
            '  </div>' +
            '  <h2 id="resumeWarningTitle">Resume Required</h2>' +
            '  <p id="resumeWarningMessage">Please upload your PDF resume in your profile before applying for this internship. Once added, you will be able to apply.</p>' +
            '  <div class="confirm-actions">' +
            '    <button type="button" class="confirm-cancel" data-resume-cancel>Later</button>' +
            '    <a href="#" class="confirm-submit confirm-warning-link" id="resumeUploadLink">' +
            '      <i class="fa-solid fa-cloud-arrow-up" aria-hidden="true"></i> Upload Resume' +
            '    </a>' +
            '  </div>' +
            '</div>';
        document.body.appendChild(modal);
        return modal;
    }

    function init() {
        const confirmModal = createConfirmModal();
        const confirmTitle = confirmModal.querySelector("#confirmTitle");
        const confirmMessage = confirmModal.querySelector("#confirmMessage");
        const confirmSubmit = confirmModal.querySelector("#confirmSubmit");

        const resumeModal = createResumeWarningModal();
        const resumeMessage = resumeModal.querySelector("#resumeWarningMessage");
        const resumeUploadLink = resumeModal.querySelector("#resumeUploadLink");

        let pendingForm = null;

        function closeConfirm() {
            confirmModal.classList.add("is-hidden");
            pendingForm = null;
        }

        function closeResumeWarning() {
            resumeModal.classList.add("is-hidden");
        }

        function openResumeWarning(form) {
            const url = form.dataset.resumeUrl || "/student/profile#resume";
            resumeUploadLink.setAttribute("href", url);

            const itemTitle = (form.dataset.itemTitle || "").trim();
            if (itemTitle) {
                resumeMessage.textContent =
                    'Please upload your PDF resume in your profile before applying for "' +
                    itemTitle +
                    '". Once your resume is added, you will be able to apply.';
            } else {
                resumeMessage.textContent =
                    "Please upload your PDF resume in your profile before applying for this internship. Once your resume is added, you will be able to apply.";
            }

            resumeModal.classList.remove("is-hidden");
            resumeUploadLink.focus();
        }

        function openConfirm(form) {
            pendingForm = form;

            const title = form.dataset.confirmTitle || "Please confirm";
            const itemTitle = (form.dataset.itemTitle || "").trim();
            const actionWord = (form.dataset.confirmAction || "").trim();
            let message = form.dataset.confirmMessage || "Are you sure you want to continue?";

            if (itemTitle && actionWord) {
                message = "Are you sure you want to " + actionWord + ' "' + itemTitle + '"?';
            }

            confirmTitle.textContent = title;
            confirmMessage.textContent = message;
            confirmSubmit.textContent = form.dataset.confirmLabel || "Confirm";

            confirmModal.classList.remove("is-hidden");
            const cancelBtn = confirmModal.querySelector(".confirm-cancel");
            if (cancelBtn) cancelBtn.focus();
        }

        document.addEventListener("submit", (event) => {
            const form = event.target;
            if (!(form instanceof HTMLFormElement) || !form.classList.contains("confirm-action")) {
                return;
            }

            event.preventDefault();

            if (form.dataset.requiresResume === "true" && form.dataset.hasResume !== "true") {
                openResumeWarning(form);
                return;
            }

            openConfirm(form);
        });

        function showFeedback(type, text) {
            let host = document.getElementById("opp-feedback");
            if (!host) {
                host = document.createElement("div");
                host.id = "opp-feedback";
                host.setAttribute("aria-live", "polite");
                host.style.cssText = "position:fixed;top:20px;right:20px;z-index:2000;max-width:360px;";
                document.body.appendChild(host);
            }

            const banner = document.createElement("div");
            banner.className = "sb-banner" + (type === "error" ? " error" : "");
            banner.setAttribute("role", type === "error" ? "alert" : "status");
            banner.innerHTML =
                '<i class="fa-solid ' + (type === "error" ? "fa-circle-exclamation" : "fa-circle-check") + ' banner-icon" aria-hidden="true"></i>' +
                '<span class="banner-text"></span>' +
                '<button type="button" class="banner-close" aria-label="Dismiss message">' +
                '<i class="fa-solid fa-xmark" aria-hidden="true"></i></button>';
            banner.querySelector(".banner-text").textContent = text;
            banner.querySelector(".banner-close").addEventListener("click", () => banner.remove());
            host.appendChild(banner);
            setTimeout(() => banner.remove(), 6000);
        }

        confirmSubmit.addEventListener("click", async () => {
            if (!pendingForm) return;
            const form = pendingForm;
            closeConfirm();

            const button = form.querySelector('button[type="submit"]');
            const originalHtml = button ? button.innerHTML : "";
            if (button) {
                button.disabled = true;
                button.textContent = "Submitting...";
            }

            try {
                // X-Requested-With routes to the controller's JSON endpoint -> no page reload.
                const response = await fetch(form.action, {
                    method: "POST",
                    headers: { "X-Requested-With": "XMLHttpRequest" },
                    credentials: "same-origin"
                });

                if (response.redirected || response.status === 401 || response.status === 403) {
                    window.location.assign(response.url || "/login");
                    return;
                }

                let data = {};
                try {
                    data = await response.json();
                } catch (_) {
                    // Non-JSON response; fall back to generic message.
                }

                const success = data.ok === true;
                showFeedback(
                    success ? "success" : "error",
                    data.message || (success ? "Done!" : "Something went wrong. Please try again.")
                );

                if (success && button) {
                    const label = (form.dataset.confirmAction || "").toLowerCase().includes("register")
                        ? "Registered" : "Applied";
                    button.innerHTML = '<i class="fa-solid fa-check"></i> ' + label;
                } else if (button) {
                    button.disabled = false;
                    button.innerHTML = originalHtml;
                }
            } catch (_) {
                showFeedback("error", "Could not reach the server. Please try again.");
                if (button) {
                    button.disabled = false;
                    button.innerHTML = originalHtml;
                }
            }
        });

        confirmModal.querySelectorAll("[data-confirm-cancel]").forEach((element) => {
            element.addEventListener("click", closeConfirm);
        });

        resumeModal.querySelectorAll("[data-resume-cancel]").forEach((element) => {
            element.addEventListener("click", closeResumeWarning);
        });

        document.addEventListener("keydown", (event) => {
            if (event.key !== "Escape") return;
            if (!resumeModal.classList.contains("is-hidden")) {
                closeResumeWarning();
            } else if (!confirmModal.classList.contains("is-hidden")) {
                closeConfirm();
            }
        });
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", init);
    } else {
        init();
    }
})();
