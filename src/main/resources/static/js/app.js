/* ==========================================================================
   DEV DESK · Comportamiento de interfaz
   Barra lateral, menús, modales, búsqueda Ctrl+K, Kanban, pestañas y filtros.
   ========================================================================== */
(function () {
    "use strict";

    var body = document.body;

    /* --------------------------------- toasts -------------------------------- */

    function icon(id) {
        return '<svg class="icon"><use href="#i-' + id + '"/></svg>';
    }

    function toast(message, type) {
        if (!message) return;
        var stack = document.getElementById("toastStack");
        if (!stack) return;
        var el = document.createElement("div");
        el.className = "toast" + (type === "error" ? " error" : "");
        el.innerHTML = icon(type === "error" ? "alert" : "check-circle") + "<span></span>";
        el.querySelector("span").textContent = message;
        stack.appendChild(el);
        setTimeout(function () {
            el.classList.add("leaving");
            setTimeout(function () { el.remove(); }, 220);
        }, 4200);
    }
    window.devDeskToast = toast;

    function escapeHtml(value) {
        return String(value == null ? "" : value)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }

    function apiRequest(url, options) {
        var config = options || {};
        config.credentials = "same-origin";
        config.headers = config.headers || {};
        config.headers["X-Requested-With"] = "XMLHttpRequest";
        if (config.json) {
            config.headers["Content-Type"] = "application/json;charset=UTF-8";
            config.body = JSON.stringify(config.json);
            delete config.json;
        }
        return fetch(url, config).then(function (response) {
            if (!response.ok) throw new Error("http-" + response.status);
            return response.json();
        });
    }

    function commandContext() {
        var el = document.getElementById("commandContext");
        return el ? el.dataset : {};
    }

    if (body.dataset.toast) toast(body.dataset.toast);
    if (body.dataset.toastError) toast(body.dataset.toastError, "error");

    var inlineToast = document.querySelector(".toast-inline");
    if (inlineToast) {
        setTimeout(function () {
            inlineToast.style.transition = "opacity .3s";
            inlineToast.style.opacity = "0";
            setTimeout(function () { inlineToast.remove(); }, 320);
        }, 5000);
    }

    /* -------------------------------- sidebar -------------------------------- */

    document.querySelectorAll("[data-sidebar-toggle]").forEach(function (btn) {
        btn.addEventListener("click", function () { body.classList.toggle("sidebar-open"); });
    });
    document.querySelectorAll("[data-sidebar-close]").forEach(function (btn) {
        btn.addEventListener("click", function () { body.classList.remove("sidebar-open"); });
    });

    /* ---------------------------- acordeón proyectos -------------------------- */

    var projectsToggle = document.querySelector("[data-projects-toggle]");
    var projectsList = document.querySelector("[data-projects-list]");
    if (projectsToggle && projectsList) {
        projectsToggle.addEventListener("click", function () {
            var willOpen = projectsList.hidden;
            projectsList.hidden = !willOpen;
            projectsToggle.setAttribute("aria-expanded", willOpen ? "true" : "false");
            var group = document.getElementById("projectAccordion");
            if (group) group.classList.toggle("open", willOpen);
        });
    }

    document.querySelectorAll("[data-demo-logout]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            var form = document.createElement("form");
            form.method = "post";
            form.action = "/logout";
            document.body.appendChild(form);
            form.submit();
        });
    });

    /* -------------------------------- dropdowns ------------------------------ */

    function closeDropdowns(except) {
        document.querySelectorAll("[data-dropdown].open").forEach(function (dd) {
            if (dd !== except) dd.classList.remove("open");
        });
    }

    document.querySelectorAll("[data-dropdown]").forEach(function (dd) {
        var toggle = dd.querySelector("[data-dropdown-toggle]");
        if (!toggle) return;
        toggle.addEventListener("click", function (event) {
            event.stopPropagation();
            var willOpen = !dd.classList.contains("open");
            closeDropdowns(dd);
            dd.classList.toggle("open", willOpen);
        });
        dd.querySelector("[data-dropdown-menu]").addEventListener("click", function (event) {
            event.stopPropagation();
        });
    });

    document.addEventListener("click", function () { closeDropdowns(null); });

    /* --------------------------------- modales ------------------------------- */

    var ticketModal = document.getElementById("ticketModal");
    var teamModal = document.getElementById("teamEditModal");

    function openModal(modal) {
        if (!modal) return;
        modal.hidden = false;
        body.classList.add("modal-open");
        var field = modal.querySelector("input:not([type=hidden]):not([type=file]), select, textarea");
        if (field) setTimeout(function () { field.focus(); }, 40);
    }

    function closeModal(modal) {
        if (!modal) return;
        modal.hidden = true;
        if (!document.querySelector(".modal-backdrop:not([hidden]), .command-backdrop:not([hidden])")) {
            body.classList.remove("modal-open");
        }
    }

    /* -------------- fecha fin de resolver calculada por SLA ------------------ */

    function formatDateTimeLocal(date) {
        function pad(n) { return String(n).padStart(2, "0"); }
        return date.getFullYear() + "-" + pad(date.getMonth() + 1) + "-" + pad(date.getDate())
            + "T" + pad(date.getHours()) + ":" + pad(date.getMinutes());
    }

    /* Las plantillas pueden fijar un SLA propio (2h, 12h, 72h...) distinto del SLA global de prioridad. */
    var activeTemplateSlaHours = null;
    var defaultTicketType = ticketModal && ticketModal.querySelector("#ticketType")
        ? ticketModal.querySelector("#ticketType").value : null;
    var defaultTicketPriority = ticketModal && ticketModal.querySelector("#ticketPriority")
        ? ticketModal.querySelector("#ticketPriority").value : null;

    function applySlaDueDate(overrideHours) {
        if (!ticketModal) return;
        var priority = ticketModal.querySelector("#ticketPriority");
        var due = ticketModal.querySelector("#ticketDueAt");
        var hint = ticketModal.querySelector("#slaHint");
        if (!priority || !due) return;

        var hours = overrideHours;
        if (hours == null || isNaN(Number(hours)) || Number(hours) <= 0) {
            var option = priority.options[priority.selectedIndex];
            hours = option ? parseInt(option.getAttribute("data-sla-hours"), 10) : NaN;
        }
        hours = parseInt(hours, 10);
        if (!isNaN(hours) && hours > 0) {
            var target = new Date(Date.now() + hours * 60 * 60 * 1000);
            target.setSeconds(0, 0);
            due.value = formatDateTimeLocal(target);
            if (hint) hint.textContent = "SLA de " + hours + " horas aplicado. Puedes ajustar la fecha si lo necesitas.";
        }
    }

    document.addEventListener("change", function (event) {
        if (event.target && event.target.id === "ticketPriority") {
            activeTemplateSlaHours = null;
            applySlaDueDate();
        }
    });

    /*
     * Delegación de eventos: los botones de "Nuevo ticket" y de cierre viven en
     * fragmentos que pueden repetirse (header, dashboard, admin). Delegar evita
     * que un botón quede sin listener si el DOM cambia o si otro script falla.
     */
    document.addEventListener("click", function (event) {
        var target = event.target;
        if (!target || typeof target.closest !== "function") return;

        var opener = target.closest("[data-open-ticket]");
        if (opener) {
            event.preventDefault();
            closeDropdowns(null);
            openModal(ticketModal);

            var hasTemplate = !!(opener.dataset.templateTitle && ticketModal);
            if (!hasTemplate && ticketModal) {
                /* "Nuevo ticket en blanco" no debe arrastrar el contenido de una plantilla anterior. */
                activeTemplateSlaHours = null;
                var blankFields = ["#ticketTitle", "#ticketDescription", "#ticketSteps", "#ticketTags"];
                blankFields.forEach(function (selector) {
                    var field = ticketModal.querySelector(selector);
                    if (field) field.value = "";
                });
                var blankType = ticketModal.querySelector("#ticketType");
                if (blankType && defaultTicketType) blankType.value = defaultTicketType;
                var blankPriority = ticketModal.querySelector("#ticketPriority");
                if (blankPriority && defaultTicketPriority) blankPriority.value = defaultTicketPriority;
            }

            if (opener.dataset.priority && ticketModal) {
                var priority = ticketModal.querySelector("#ticketPriority");
                if (priority) priority.value = opener.dataset.priority;
            }

            if (hasTemplate) {
                var titleField = ticketModal.querySelector("#ticketTitle");
                if (titleField) {
                    titleField.value = opener.dataset.templateTitle;
                    titleField.dispatchEvent(new Event("input", { bubbles: true }));
                }
                var descriptionField = ticketModal.querySelector("#ticketDescription");
                if (descriptionField) descriptionField.value = opener.dataset.templateBody || "";
                var stepsField = ticketModal.querySelector("#ticketSteps");
                if (stepsField) stepsField.value = opener.dataset.templateSteps || "";
                var tagsField = ticketModal.querySelector("#ticketTags");
                if (tagsField) tagsField.value = opener.dataset.templateTags || "";
                var typeField = ticketModal.querySelector("#ticketType");
                if (typeField && opener.dataset.templateType) typeField.value = opener.dataset.templateType;
                var templatePriority = ticketModal.querySelector("#ticketPriority");
                if (templatePriority && opener.dataset.templatePriority) {
                    templatePriority.value = opener.dataset.templatePriority;
                }
                activeTemplateSlaHours = opener.dataset.templateSla
                    ? parseInt(opener.dataset.templateSla, 10)
                    : null;
            }

            applySlaDueDate(activeTemplateSlaHours);
            return;
        }

        var closer = target.closest("[data-modal-close]");
        if (closer) {
            event.preventDefault();
            closeModal(closer.closest(".modal-backdrop"));
        }
    });

    document.querySelectorAll(".modal-backdrop").forEach(function (backdrop) {
        backdrop.addEventListener("mousedown", function (event) {
            if (event.target === backdrop) closeModal(backdrop);
        });
    });

    /* Evita doble envío y da feedback inmediato al crear el ticket. */
    var ticketForm = document.getElementById("ticketForm");
    if (ticketForm) {
        ticketForm.addEventListener("submit", function (event) {
            if (ticketForm.dataset.submitting === "1") {
                event.preventDefault();
                return;
            }
            ticketForm.dataset.submitting = "1";
            var submit = ticketForm.querySelector('button[type="submit"]');
            if (submit) {
                submit.classList.add("is-loading");
                submit.innerHTML = icon("loader") + " Creando ticket…";
            }
        });
    }

    /* -------------------------------- archivos ------------------------------- */

    var uploadZone = document.getElementById("uploadZone");
    var fileInput = document.getElementById("ticketFiles");
    var fileList = document.getElementById("fileList");
    var browseFiles = document.getElementById("browseFiles");
    var selectedFiles = [];
    var transfer = new DataTransfer();

    function humanSize(bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(0) + " KB";
        return (bytes / 1024 / 1024).toFixed(1) + " MB";
    }

    function syncFiles() {
        if (!fileInput) return;
        transfer = new DataTransfer();
        selectedFiles.forEach(function (file) { transfer.items.add(file); });
        fileInput.files = transfer.files;
        if (!fileList) return;
        fileList.innerHTML = "";
        selectedFiles.forEach(function (file, index) {
            var row = document.createElement("div");
            row.className = "file-row";
            row.innerHTML = icon("file") +
                '<span class="file-name"></span>' +
                '<span class="file-size"></span>' +
                '<button type="button" aria-label="Quitar archivo">' + icon("x") + "</button>";
            row.querySelector(".file-name").textContent = file.name;
            row.querySelector(".file-size").textContent = humanSize(file.size);
            row.querySelector("button").addEventListener("click", function () {
                selectedFiles.splice(index, 1);
                syncFiles();
            });
            fileList.appendChild(row);
        });
    }

    function addFiles(list) {
        Array.prototype.forEach.call(list, function (file) {
            var duplicate = selectedFiles.some(function (current) {
                return current.name === file.name && current.size === file.size;
            });
            if (!duplicate && selectedFiles.length < 8) selectedFiles.push(file);
        });
        syncFiles();
    }

    if (uploadZone) {
        uploadZone.addEventListener("click", function (event) {
            if (!fileInput) return;
            if (event.target !== browseFiles) fileInput.click();
        });
        uploadZone.addEventListener("keydown", function (event) {
            if (!fileInput) return;
            if (event.key === "Enter" || event.key === " ") {
                event.preventDefault();
                fileInput.click();
            }
        });
        if (browseFiles) {
            browseFiles.addEventListener("click", function (event) {
                event.stopPropagation();
                if (fileInput) fileInput.click();
            });
        }
        ["dragenter", "dragover"].forEach(function (name) {
            uploadZone.addEventListener(name, function (event) {
                event.preventDefault();
                uploadZone.classList.add("dragover");
            });
        });
        ["dragleave", "drop"].forEach(function (name) {
            uploadZone.addEventListener(name, function (event) {
                event.preventDefault();
                uploadZone.classList.remove("dragover");
            });
        });
        uploadZone.addEventListener("drop", function (event) {
            if (event.dataTransfer && event.dataTransfer.files) addFiles(event.dataTransfer.files);
        });
    }
    if (fileInput) {
        fileInput.addEventListener("change", function () {
            selectedFiles = [];
            addFiles(fileInput.files);
        });
    }

    /* --------------------------- búsqueda Ctrl + K --------------------------- */

    var palette = document.getElementById("commandPalette");
    var commandInput = document.getElementById("commandInput");
    var commandResults = document.getElementById("commandResults");
    var paletteItems = [];
    var paletteIndex = -1;
    var searchTimer = null;

    var emptyPalette = commandResults ? commandResults.innerHTML : "";

    function openPalette() {
        if (!palette) return;
        closeDropdowns(null);
        palette.hidden = false;
        body.classList.add("modal-open");
        if (commandInput) {
            commandInput.value = "";
            setTimeout(function () { commandInput.focus(); }, 40);
        }
        if (commandResults) commandResults.innerHTML = emptyPalette;
        paletteItems = [];
        paletteIndex = -1;
    }

    function closePalette() {
        if (!palette) return;
        palette.hidden = true;
        body.classList.remove("modal-open");
    }

    document.querySelectorAll("[data-command-open]").forEach(function (btn) {
        btn.addEventListener("click", openPalette);
    });

    function setActive(index) {
        paletteItems.forEach(function (item) { item.classList.remove("active"); });
        if (index < 0 || index >= paletteItems.length) { paletteIndex = -1; return; }
        paletteIndex = index;
        paletteItems[index].classList.add("active");
        paletteItems[index].scrollIntoView({ block: "nearest" });
    }

    function renderSearch(result) {
        if (!commandResults) return;
        paletteItems = [];
        paletteIndex = -1;
        if (!result || result.total === 0) {
            commandResults.innerHTML =
                '<div class="command-empty"><span class="command-illustration">' + icon("search") + "</span>" +
                "<strong>Sin resultados</strong><p>Prueba con otro código, título, dev o etiqueta.</p></div>";
            return;
        }
        var html = "";

        function group(label, items) {
            if (!items || !items.length) return;
            html += '<div class="command-group-label">' + label + "</div>";
            items.forEach(function (item) {
                html += '<a class="command-item" href="' + item.url + '" data-command-item>' +
                    '<span class="command-icon">' + icon(item.icon || (item.kind === "wiki" ? "book" : "ticket")) + "</span>" +
                    '<span class="command-item-body"><strong></strong><span></span></span>' +
                    (item.badge ? '<span class="badge badge-slate"></span>' : "") +
                    '<span class="command-enter">↵</span></a>';
            });
        }

        group("Tickets", result.tickets);
        group("Base de conocimiento", result.articles);
        commandResults.innerHTML = html;

        var titles = [];
        (result.tickets || []).forEach(function (item) { titles.push(item); });
        (result.articles || []).forEach(function (item) { titles.push(item); });

        commandResults.querySelectorAll("[data-command-item]").forEach(function (link, index) {
            var item = titles[index];
            link.querySelector(".command-item-body strong").textContent = item.title;
            link.querySelector(".command-item-body span").textContent = item.subtitle || "";
            var badge = link.querySelector(".badge");
            if (badge) badge.textContent = item.badge;
            link.addEventListener("mouseenter", function () { setActive(index); });
            paletteItems.push(link);
        });
    }

    /* -------------------- comandos de acción en la paleta (>) ------------------ */

    function paletteUsers() {
        var select = document.getElementById("ticketAssignee");
        if (!select) return [];
        return Array.prototype.map.call(select.options, function (option) {
            return { id: option.value, name: option.textContent.trim() };
        }).filter(function (user) { return !!user.id; });
    }

    function renderCommands(text) {
        if (!commandResults) return;
        var ctx = commandContext();
        var ticketId = ctx.ticketId;
        var needle = (text || "").toLowerCase();
        var commands = [];

        if (!ticketId) {
            commandResults.innerHTML = '<div class="command-empty"><strong>Acciones rápidas</strong>'
                + '<p>Abre un ticket para poder asignarlo, pausar su reloj o moverlo a QA.</p></div>';
            paletteItems = [];
            paletteIndex = -1;
            return;
        }

        paletteUsers().forEach(function (user) {
            commands.push({
                icon: "user",
                title: "Asignar a " + user.name,
                subtitle: (ctx.ticketCode || "Ticket") + " · reasigna el responsable",
                match: "asignar a " + user.name,
                run: function () {
                    return apiRequest("/api/tickets/bulk", {
                        method: "POST",
                        json: { ids: [Number(ticketId)], assigneeId: Number(user.id) }
                    }).then(function (data) { toast(data.message || "Ticket reasignado"); });
                }
            });
        });

        commands.push({
            icon: "check",
            title: "Pausar reloj",
            subtitle: (ctx.ticketCode || "Ticket") + " · detiene el cronómetro activo",
            match: "pausar reloj pausar reloj cronometro detener",
            run: function () {
                return apiRequest("/api/tickets/" + ticketId + "/time/stop", { method: "POST" })
                    .then(function () { toast("Cronómetro detenido · tiempo guardado"); });
            }
        });

        commands.push({
            icon: "shield",
            title: "Cambiar a QA",
            subtitle: (ctx.ticketCode || "Ticket") + " · mueve el ticket a En revisión",
            match: "cambiar a qa qa revision code review",
            run: function () {
                return apiRequest("/api/tickets/" + ticketId + "/transition?action=SEND_TO_REVIEW", { method: "POST" })
                    .then(function (data) { toast(data.message || "Ticket movido a QA"); });
            }
        });

        var filtered = commands.filter(function (command) {
            return !needle || command.match.toLowerCase().indexOf(needle) !== -1;
        });

        if (!filtered.length) {
            commandResults.innerHTML = '<div class="command-empty"><strong>Sin acciones</strong>'
                + '<p>Prueba con <code>asignar</code>, <code>pausar</code> o <code>QA</code>.</p></div>';
            paletteItems = [];
            paletteIndex = -1;
            return;
        }

        var html = '<div class="command-group-label">Acciones sobre ' + escapeHtml(ctx.ticketCode || "el ticket") + "</div>";
        filtered.forEach(function (command, index) {
            html += '<button type="button" class="command-item" data-command-action="' + index + '">'
                + '<span class="command-icon">' + icon(command.icon) + "</span>"
                + '<span class="command-item-body"><strong></strong><span></span></span>'
                + '<span class="command-enter">↵</span></button>';
        });
        commandResults.innerHTML = html;

        paletteItems = [];
        paletteIndex = -1;
        commandResults.querySelectorAll("[data-command-action]").forEach(function (button, index) {
            var command = filtered[index];
            button.querySelector("strong").textContent = command.title;
            button.querySelector(".command-item-body span").textContent = command.subtitle;
            button.addEventListener("mouseenter", function () { setActive(index); });
            button.addEventListener("click", function () {
                closePalette();
                command.run().catch(function () { toast("No se pudo ejecutar la acción", "error"); })
                    .then(function () { setTimeout(function () { window.location.reload(); }, 550); });
            });
            paletteItems.push(button);
        });
    }

    function runSearch(query) {
        if (!commandResults) return;
        if (!query) {
            commandResults.innerHTML = emptyPalette;
            paletteItems = [];
            paletteIndex = -1;
            return;
        }
        if (query.charAt(0) === ">") {
            renderCommands(query.substring(1).trim());
            return;
        }
        fetch("/api/search?q=" + encodeURIComponent(query), { headers: { "Accept": "application/json" } })
            .then(function (response) {
                if (!response.ok) throw new Error("search");
                return response.json();
            })
            .then(renderSearch)
            .catch(function () {
                commandResults.innerHTML =
                    '<div class="command-empty"><strong>No se pudo buscar</strong><p>Inténtalo de nuevo.</p></div>';
            });
    }

    if (commandInput) {
        commandInput.addEventListener("input", function () {
            var query = commandInput.value.trim();
            clearTimeout(searchTimer);
            searchTimer = setTimeout(function () { runSearch(query); }, 170);
        });
    }
    if (palette) {
        palette.addEventListener("mousedown", function (event) {
            if (event.target === palette) closePalette();
        });
    }

    document.addEventListener("keydown", function (event) {
        if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === "k") {
            event.preventDefault();
            if (palette && palette.hidden) openPalette(); else closePalette();
            return;
        }
        if (event.key === "Escape") {
            if (palette && !palette.hidden) { closePalette(); return; }
            if (attachmentPreview && !attachmentPreview.hidden) { closeAttachmentPreview(); return; }
            if (drawer && !drawer.hidden) { closeDrawer(); return; }
            if (ticketModal && !ticketModal.hidden) { closeModal(ticketModal); return; }
            if (teamModal && !teamModal.hidden) { closeModal(teamModal); return; }
            closeDropdowns(null);
            body.classList.remove("sidebar-open");
        }
        if (palette && !palette.hidden && paletteItems.length) {
            if (event.key === "ArrowDown") {
                event.preventDefault();
                setActive(paletteIndex + 1 >= paletteItems.length ? 0 : paletteIndex + 1);
            } else if (event.key === "ArrowUp") {
                event.preventDefault();
                setActive(paletteIndex - 1 < 0 ? paletteItems.length - 1 : paletteIndex - 1);
            } else if (event.key === "Enter" && paletteIndex >= 0) {
                event.preventDefault();
                paletteItems[paletteIndex].click();
            }
        }
    });

    /* ---------------------- motivo obligatorio del Kanban -------------------- */

    var reasonModal = document.getElementById("reasonModal");
    var reasonText = document.getElementById("reasonText");
    var reasonError = document.getElementById("reasonError");
    var reasonSubtitle = document.getElementById("reasonSubtitle");
    var reasonConfirm = document.getElementById("reasonConfirm");
    var pendingMove = null;

    var statusLabels = {
        backlog: "Backlog",
        analysis: "En análisis",
        development: "Desarrollo",
        review: "Revisión",
        resolved: "Resuelto"
    };

    function openReasonModal(code, fromStatus, toStatus, callback) {
        if (!reasonModal) {
            toast("No se pudo abrir el formulario de motivo. Recarga la página.", "error");
            return;
        }
        if (reasonSubtitle) {
            reasonSubtitle.textContent = code + " · "
                + (statusLabels[fromStatus] || fromStatus) + " → "
                + (statusLabels[toStatus] || toStatus);
        }
        if (reasonText) reasonText.value = "";
        if (reasonError) reasonError.hidden = true;
        pendingMove = callback;
        openModal(reasonModal);
    }

    if (reasonConfirm) {
        reasonConfirm.addEventListener("click", function () {
            var value = reasonText ? reasonText.value.trim() : "";
            if (!value) {
                if (reasonError) reasonError.hidden = false;
                if (reasonText) reasonText.focus();
                return;
            }
            var callback = pendingMove;
            pendingMove = null;
            closeModal(reasonModal);
            if (callback) callback(value);
        });
    }

    if (reasonText) {
        reasonText.addEventListener("input", function () {
            if (reasonError) reasonError.hidden = true;
        });
    }

    /* --------------------------------- Kanban -------------------------------- */

    var draggedCard = null;

    document.querySelectorAll(".kanban-card[draggable]").forEach(function (card) {
        card.addEventListener("dragstart", function (event) {
            draggedCard = card;
            card.classList.add("dragging");
            event.dataTransfer.effectAllowed = "move";
            try { event.dataTransfer.setData("text/plain", card.dataset.ticketId); } catch (e) { /* noop */ }
        });
        card.addEventListener("dragend", function () {
            card.classList.remove("dragging");
            document.querySelectorAll(".kanban-dropzone.drag-over").forEach(function (zone) {
                zone.classList.remove("drag-over");
            });
        });
    });

    function refreshColumn(column) {
        var zone = column.querySelector("[data-dropzone]");
        var cards = zone.querySelectorAll(".kanban-card");
        var count = column.querySelector(".kanban-count");
        if (count) count.textContent = cards.length;
        var empty = zone.querySelector(".kanban-empty");
        if (cards.length === 0 && !empty) {
            empty = document.createElement("div");
            empty.className = "kanban-empty";
            empty.textContent = "Arrastra un ticket aquí";
            zone.appendChild(empty);
        } else if (cards.length > 0 && empty) {
            empty.remove();
        }
    }

    document.querySelectorAll("[data-dropzone]").forEach(function (zone) {
        zone.addEventListener("dragover", function (event) {
            event.preventDefault();
            event.dataTransfer.dropEffect = "move";
            zone.classList.add("drag-over");
        });
        zone.addEventListener("dragleave", function (event) {
            if (!zone.contains(event.relatedTarget)) zone.classList.remove("drag-over");
        });
        zone.addEventListener("drop", function (event) {
            event.preventDefault();
            zone.classList.remove("drag-over");
            if (!draggedCard) return;

            var card = draggedCard;
            var ticketId = card.dataset.ticketId;
            var column = zone.closest(".kanban-column");
            var newStatus = column.dataset.status;
            var oldStatus = card.dataset.status;
            if (oldStatus === newStatus) return;
            var previousColumn = card.closest(".kanban-column");

            function applyMove(comment) {
                card.dataset.status = newStatus;
                zone.appendChild(card);
                var empty = zone.querySelector(".kanban-empty");
                if (empty) empty.remove();
                refreshColumn(column);
                if (previousColumn) refreshColumn(previousColumn);

                var body = "status=" + encodeURIComponent(newStatus.toUpperCase());
                if (comment) body += "&comment=" + encodeURIComponent(comment);
                fetch("/api/tickets/" + ticketId + "/status", {
                    method: "POST",
                    headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
                    body: body
                })
                    .then(function (response) {
                        if (!response.ok) throw new Error("status");
                        return response.json();
                    })
                    .then(function (data) { toast(data.message || "Estado actualizado"); })
                    .catch(function () {
                        toast("No se pudo actualizar el estado. Recargando el tablero.", "error");
                        setTimeout(function () { window.location.reload(); }, 1200);
                    });
            }

            var needsComment = (oldStatus === "review" && newStatus === "development")
                || (oldStatus === "resolved" && newStatus === "analysis");
            if (needsComment) {
                openReasonModal(card.dataset.ticketCode || ticketId, oldStatus, newStatus, applyMove);
                return;
            }
            applyMove(null);
        });
    });

    /* --------------------------------- pestañas ------------------------------ */

    document.querySelectorAll("[data-tab-target]").forEach(function (tab) {
        tab.addEventListener("click", function () {
            var group = tab.closest(".card") || document;
            group.querySelectorAll("[data-tab-target]").forEach(function (other) {
                other.classList.toggle("active", other === tab);
            });
            group.querySelectorAll("[data-tab-panel]").forEach(function (panel) {
                panel.classList.toggle("active", panel.dataset.tabPanel === tab.dataset.tabTarget);
            });
        });
    });

    /* -------------------------- auditoría y adjuntos ------------------------- */

    document.querySelectorAll("[data-audit-target]").forEach(function (tab) {
        tab.addEventListener("click", function () {
            var group = tab.closest("#audit") || tab.closest(".card") || document;
            group.querySelectorAll("[data-audit-target]").forEach(function (other) {
                other.classList.toggle("active", other === tab);
            });
            var target = tab.dataset.auditTarget;
            var visible = 0;
            group.querySelectorAll(".timeline-item[data-audit-category]").forEach(function (item) {
                var show = target === "all" || item.dataset.auditCategory === target;
                item.hidden = !show;
                if (show) visible++;
            });
            var empty = document.getElementById("auditFilterEmpty");
            if (empty) empty.hidden = visible > 0;
        });
    });

    var attachmentPreview = document.getElementById("attachmentPreview");
    var attachmentPreviewBody = document.getElementById("attachmentPreviewBody");
    var attachmentPreviewTitle = document.getElementById("attachmentPreviewTitle");

    function closeAttachmentPreview() {
        if (!attachmentPreview) return;
        attachmentPreview.hidden = true;
        body.classList.remove("modal-open");
    }

    document.querySelectorAll("[data-preview-url]").forEach(function (button) {
        button.addEventListener("click", function () {
            if (!attachmentPreview || !attachmentPreviewBody) return;
            var url = button.dataset.previewUrl;
            var name = button.dataset.previewName || "Adjunto";
            var kind = button.dataset.previewKind || "file";
            if (attachmentPreviewTitle) attachmentPreviewTitle.textContent = name;
            var safeUrl = escapeHtml(url);
            var safeName = escapeHtml(name);

            if (kind === "image") {
                attachmentPreviewBody.innerHTML = '<div class="preview-image-wrap"><img src="' + safeUrl
                    + '" alt="' + safeName + '"/></div>';
            } else if (kind === "video") {
                attachmentPreviewBody.innerHTML = '<div class="preview-video-wrap"><video controls src="'
                    + safeUrl + '"></video></div>';
            } else if (kind === "log" || kind === "json") {
                attachmentPreviewBody.innerHTML = '<div class="preview-text-wrap"><pre>Cargando…</pre></div>';
                fetch(url, { credentials: "same-origin" })
                    .then(function (response) { return response.text(); })
                    .then(function (text) {
                        var pre = attachmentPreviewBody.querySelector("pre");
                        if (pre) pre.textContent = text;
                    })
                    .catch(function () {
                        attachmentPreviewBody.innerHTML = '<div class="preview-fallback">'
                            + icon("alert") + '<p>No se pudo cargar el contenido en línea.</p>'
                            + '<a class="btn btn-secondary btn-sm" href="' + safeUrl + '" target="_blank" rel="noopener">Abrir archivo</a></div>';
                    });
            } else {
                var label = kind === "archive" ? "archivo comprimido" : "archivo";
                attachmentPreviewBody.innerHTML = '<div class="preview-fallback">' + icon("file")
                    + '<p>Vista previa no disponible para este ' + label + '.</p>'
                    + '<a class="btn btn-secondary btn-sm" href="' + safeUrl + '" target="_blank" rel="noopener">Abrir ' + label + '</a></div>';
            }
            attachmentPreview.hidden = false;
            body.classList.add("modal-open");
        });
    });
    document.querySelectorAll("[data-preview-close]").forEach(function (button) {
        button.addEventListener("click", closeAttachmentPreview);
    });
    if (attachmentPreview) {
        attachmentPreview.addEventListener("mousedown", function (event) {
            if (event.target === attachmentPreview) closeAttachmentPreview();
        });
    }

    /* --------------------------- DoD como puerta ----------------------------- */

    var dodForm = document.querySelector(".dod-form");
    var dodCheckboxes = Array.prototype.slice.call(document.querySelectorAll(".dod-checkbox"));
    var dodBadge = document.getElementById("dodBadge");
    var dodHint = document.getElementById("dodHint");
    var propertyForm = document.querySelector(".property-form[data-dod-gate]");

    function dodValues() {
        var values = {};
        dodCheckboxes.forEach(function (box) { values[box.name] = box.checked; });
        return values;
    }

    var dodSavedValues = dodValues();
    var dodSavedComplete = !!propertyForm && propertyForm.dataset.dodGate === "false";

    function applyDoD(complete, saving) {
        var unlocked = complete && !saving;
        if (dodBadge) {
            dodBadge.textContent = saving ? "Guardando…" : (complete ? "Completado" : "Pendiente");
            dodBadge.className = "badge " + (unlocked ? "badge-green" : "badge-amber");
        }
        if (dodHint) {
            dodHint.hidden = complete;
        }
        if (propertyForm) {
            propertyForm.dataset.dodGate = unlocked ? "false" : "true";
            var status = propertyForm.querySelector("select[name='status']");
            var alreadyResolved = propertyForm.dataset.ticketResolved === "true";
            if (status) {
                Array.prototype.forEach.call(status.options, function (option) {
                    if (String(option.value).toUpperCase() === "RESOLVED") {
                        option.disabled = !unlocked && !alreadyResolved;
                    }
                });
            }
        }
    }

    function restoreDoD() {
        dodCheckboxes.forEach(function (box) {
            box.checked = !!dodSavedValues[box.name];
        });
        applyDoD(dodSavedComplete, false);
    }

    dodCheckboxes.forEach(function (box) {
        box.addEventListener("change", function () {
            if (box.disabled) return;
            var complete = dodCheckboxes.length === 3 && dodCheckboxes.every(function (item) {
                return item.checked;
            });
            var match = dodForm && String(dodForm.action).match(/\/tickets\/(\d+)\/definition-of-done/);
            if (!match) {
                applyDoD(complete, false);
                return;
            }
            applyDoD(complete, true);
            apiRequest("/api/tickets/" + match[1] + "/definition-of-done", {
                method: "POST",
                json: dodValues()
            }).then(function (data) {
                dodSavedValues = dodValues();
                dodSavedComplete = !!data.complete;
                applyDoD(dodSavedComplete, false);
                if (dodSavedComplete) toast(data.message || "Checklist guardado");
            }).catch(function () {
                toast("No se pudo guardar el checklist. Vuelve a intentarlo.", "error");
                restoreDoD();
            });
        });
    });
    applyDoD(dodSavedComplete, false);

    document.querySelectorAll(".property-form[data-dod-gate]").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            var status = form.querySelector("select[name='status']");
            if (form.dataset.dodGate === "true" && status
                    && String(status.value).toUpperCase() === "RESOLVED") {
                event.preventDefault();
                toast("Completa el checklist de cierre (DoD) antes de resolver el ticket.", "error");
                var dod = document.getElementById("dod");
                if (dod) dod.scrollIntoView({ behavior: "smooth", block: "center" });
            }
        });
    });

    /* ------------------------- cronómetro en vivo ---------------------------- */

    var liveElapsed = document.getElementById("liveElapsed");
    var timerState = document.getElementById("timerState");
    var stripTimerLabel = document.getElementById("stripTimerLabel");
    var timerStartInfo = document.getElementById("timerStartInfo");
    var timerEndInfo = document.getElementById("timerEndInfo");

    function formatElapsed(totalSeconds) {
        var seconds = Math.max(0, Math.floor(totalSeconds));
        var hours = Math.floor(seconds / 3600);
        var minutes = Math.floor((seconds % 3600) / 60);
        var rest = seconds % 60;
        return (hours > 0 ? hours + "h " : "") + minutes + "m " + rest + "s";
    }

    function tickLiveTimer() {
        if (!liveElapsed) return;
        var baseSeconds = liveElapsed.dataset.spentSeconds != null
            ? Number(liveElapsed.dataset.spentSeconds || 0)
            : Number(liveElapsed.dataset.spentMinutes || 0) * 60;
        var startMillis = Number(liveElapsed.dataset.startMillis || 0);
        var runningSeconds = startMillis
            ? Math.max(0, Math.floor((Date.now() - startMillis) / 1000))
            : 0;
        liveElapsed.textContent = formatElapsed(baseSeconds + runningSeconds);
    }

    if (liveElapsed) {
        tickLiveTimer();
        setInterval(tickLiveTimer, 1000);
    }

    function nowLabel() {
        var now = new Date();
        return now.toLocaleDateString("es-ES", { day: "numeric", month: "short" })
            + " · " + now.toLocaleTimeString("es-ES", { hour: "2-digit", minute: "2-digit" });
    }

    function applyTimerState(data, action) {
        if (liveElapsed) {
            var baseSeconds = data.spentSeconds != null
                ? Number(data.spentSeconds || 0)
                : Number(data.spentMinutes || 0) * 60;
            liveElapsed.dataset.spentSeconds = baseSeconds;
            liveElapsed.dataset.spentMinutes = Math.floor(baseSeconds / 60);
            liveElapsed.dataset.startMillis = data.startMillis || 0;
            liveElapsed.dataset.active = data.active ? "true" : "false";
            tickLiveTimer();
        }
        var tracker = document.querySelector(".time-tracker");
        if (tracker) {
            tracker.classList.toggle("is-running", !!data.active);
            tracker.classList.toggle("is-stopped", !data.active);
        }
        if (timerState) timerState.textContent = data.active ? "En marcha" : "Detenido";
        if (stripTimerLabel) {
            stripTimerLabel.textContent = data.active ? "Cronómetro en marcha" : "Cronómetro detenido";
        }
        document.querySelectorAll("[data-timer-form]").forEach(function (form) {
            var show = data.active ? form.dataset.timerForm === "stop"
                                   : form.dataset.timerForm === "start";
            form.hidden = !show;
        });
        if (timerStartInfo) {
            timerStartInfo.hidden = !data.active;
            if (data.active) timerStartInfo.innerHTML = "Cronómetro iniciado <span>ahora</span>";
        }
        if (timerEndInfo) {
            timerEndInfo.hidden = !!data.active;
            if (!data.active) {
                timerEndInfo.innerHTML = "Última sesión finalizada: <span>" + nowLabel() + "</span>";
            }
        }
        if (action === "stop" && data.active === false) {
            var mini = document.getElementById("miniPlayer");
            if (mini) mini.hidden = true;
        }
    }

    document.querySelectorAll("[data-timer-form]").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            event.preventDefault();
            var action = form.dataset.timerForm;
            var match = String(form.action).match(/\/tickets\/(\d+)\/time\/(start|stop)/);
            if (!match) { form.submit(); return; }
            var button = form.querySelector("button");
            if (button) button.disabled = true;
            apiRequest("/api/tickets/" + match[1] + "/time/" + action, { method: "POST" })
                .then(function (data) {
                    applyTimerState(data, action);
                    toast(data.message || (action === "start"
                        ? "Cronómetro iniciado" : "Tiempo guardado en el ticket"));
                })
                .catch(function () {
                    toast("No se pudo actualizar el cronómetro. Inténtalo de nuevo.", "error");
                })
                .then(function () { if (button) button.disabled = false; });
        });
    });

    /* ------------------------------ copiar / scroll -------------------------- */

    document.querySelectorAll("[data-copy]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            var value = btn.dataset.copyValue || "";
            if (value.charAt(0) === "/" && value.indexOf("//") !== 0 && window.location) {
                value = window.location.origin + value;
            }
            function fallback() {
                var area = document.createElement("textarea");
                area.value = value;
                area.style.position = "fixed";
                area.style.opacity = "0";
                document.body.appendChild(area);
                area.select();
                try { document.execCommand("copy"); } catch (e) { /* noop */ }
                area.remove();
            }
            if (navigator.clipboard && window.isSecureContext) {
                navigator.clipboard.writeText(value).catch(fallback);
            } else {
                fallback();
            }
            toast(value.length > 56 ? "Enlace copiado al portapapeles" : "Copiado: " + value);
        });
    });

    document.querySelectorAll("[data-scroll-to]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            var target = document.getElementById(btn.dataset.scrollTo);
            if (!target) return;
            target.scrollIntoView({ behavior: "smooth", block: "center" });
            var field = target.querySelector("select, input, textarea, button");
            if (field) setTimeout(function () { field.focus(); }, 350);
        });
    });

    /* --------------------------- edición del equipo -------------------------- */

    function setSelect(id, value) {
        var select = document.getElementById(id);
        if (!select || value == null) return;
        select.value = value;
        if (select.value !== value) {
            Array.prototype.forEach.call(select.options, function (option) {
                if (option.value.toUpperCase() === String(value).toUpperCase()) select.value = option.value;
            });
        }
    }

    document.querySelectorAll("[data-team-edit]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            if (!teamModal) return;
            document.getElementById("teamEditForm").action = "/admin/team/" + btn.dataset.teamEdit;
            var subtitle = document.getElementById("teamEditSubtitle");
            if (subtitle) subtitle.textContent = "Actualiza el perfil de " + (btn.dataset.userName || "el desarrollador") + ".";
            setSelect("teamRole", btn.dataset.userRole);
            setSelect("teamSpecialty", btn.dataset.userSpecialty);
            var shift = document.getElementById("teamShift");
            if (shift) shift.value = btn.dataset.userShift || "";
            var active = document.getElementById("teamActive");
            if (active) active.checked = String(btn.dataset.userActive) === "true";
            var selectedTeams = String(btn.dataset.userTeams || "").split(",").filter(Boolean);
            document.querySelectorAll('#teamEditForm input[name="teamIds"]').forEach(function (box) {
                box.checked = selectedTeams.indexOf(box.value) !== -1;
            });
            openModal(teamModal);
        });
    });

    /* ---------------------------------- wiki --------------------------------- */

    var wikiSearch = document.getElementById("wikiSearch");
    var wikiGrid = document.getElementById("wikiGrid");
    var wikiEmpty = document.getElementById("wikiEmpty");
    var wikiType = "all";
    var wikiCategory = "all";

    function filterWiki() {
        if (!wikiGrid) return;
        var query = wikiSearch ? wikiSearch.value.trim().toLowerCase() : "";
        var visible = 0;
        wikiGrid.querySelectorAll("[data-wiki-type]").forEach(function (card) {
            var matchesType = wikiType === "all" || card.dataset.wikiType === wikiType;
            var matchesCategory = wikiCategory === "all" ||
                (card.dataset.wikiCategory || "").toLowerCase() === wikiCategory.toLowerCase();
            var matchesQuery = !query || (card.dataset.wikiSearch || "").toLowerCase().indexOf(query) !== -1;
            var show = matchesType && matchesCategory && matchesQuery;
            card.hidden = !show;
            if (show) visible++;
        });
        if (wikiEmpty) wikiEmpty.hidden = visible > 0;
    }

    document.querySelectorAll("[data-wiki-filter]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            wikiType = btn.dataset.wikiFilter;
            document.querySelectorAll("[data-wiki-filter]").forEach(function (other) {
                other.classList.toggle("active", other === btn);
            });
            filterWiki();
        });
    });

    document.querySelectorAll("[data-wiki-category]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            wikiCategory = btn.dataset.wikiCategory;
            document.querySelectorAll("[data-wiki-category]").forEach(function (other) {
                other.classList.toggle("active", other === btn);
            });
            filterWiki();
        });
    });

    if (wikiSearch) wikiSearch.addEventListener("input", filterWiki);
    document.querySelectorAll("[data-wiki-reset]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            wikiType = "all";
            wikiCategory = "all";
            if (wikiSearch) wikiSearch.value = "";
            document.querySelectorAll("[data-wiki-filter]").forEach(function (other) {
                other.classList.toggle("active", other.dataset.wikiFilter === "all");
            });
            document.querySelectorAll("[data-wiki-category]").forEach(function (other) {
                other.classList.toggle("active", other.dataset.wikiCategory === "all");
            });
            filterWiki();
        });
    });

    /* ----------------------------- notificaciones ---------------------------- */

    document.querySelectorAll("[data-notif-filter]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            var onlyUnread = btn.dataset.notifFilter === "unread";
            document.querySelectorAll("[data-notif-filter]").forEach(function (other) {
                other.classList.toggle("active", other === btn);
            });
            var visible = 0;
            document.querySelectorAll("#notificationList .notification-row").forEach(function (row) {
                var show = !onlyUnread || row.dataset.read === "false";
                row.hidden = !show;
                if (show) visible++;
            });
            var empty = document.getElementById("notificationEmpty");
            if (empty) empty.hidden = !(onlyUnread && visible === 0);
        });
    });

    document.querySelectorAll("[data-pref]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            if (btn.dataset.busy === "1") return;
            var next = btn.getAttribute("aria-pressed") !== "true";
            var previous = !next;
            function paint(value) {
                btn.setAttribute("aria-pressed", value ? "true" : "false");
                btn.classList.toggle("is-on", value);
            }
            paint(next);
            btn.dataset.busy = "1";
            fetch("/api/notifications/preferences", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8",
                    "X-Requested-With": "XMLHttpRequest"
                },
                body: "pref=" + encodeURIComponent(btn.dataset.pref) + "&enabled=" + next
            }).then(function (response) {
                if (!response.ok) throw new Error("No se pudo guardar");
                return response.json();
            }).then(function () {
                toast("Preferencia actualizada");
            }).catch(function () {
                paint(previous);
                toast("No se pudo guardar la preferencia", "error");
            }).then(function () {
                delete btn.dataset.busy;
            });
        });
    });

    /* ------------------------- formularios con cambios ----------------------- */

    document.querySelectorAll("form").forEach(function (form) {
        form.addEventListener("submit", function () {
            var submit = form.querySelector('button[type="submit"]');
            if (!submit || submit.dataset.busy) return;
            submit.dataset.busy = "1";
            setTimeout(function () {
                submit.disabled = true;
                submit.style.opacity = ".7";
            }, 10);
        });
    });

    /* ----------------------------- filtros tickets --------------------------- */

    var filterForm = document.querySelector(".filter-form");
    if (filterForm) {
        filterForm.querySelectorAll("select").forEach(function (select) {
            select.addEventListener("change", function () { filterForm.submit(); });
        });
    }

    /* ---------------------- selección y acciones en lote --------------------- */

    var bulkBar = document.getElementById("bulkBar");
    var bulkCount = document.getElementById("bulkCount");
    var selectAll = document.getElementById("selectAllTickets");
    var ticketChecks = Array.prototype.slice.call(document.querySelectorAll(".ticket-check"));

    function selectedChecks() {
        return ticketChecks.filter(function (check) { return check.checked; });
    }

    function syncBulkBar() {
        var selected = selectedChecks();
        if (bulkCount) bulkCount.textContent = selected.length;
        if (bulkBar) bulkBar.hidden = selected.length === 0;
        if (selectAll) {
            selectAll.checked = ticketChecks.length > 0 && selected.length === ticketChecks.length;
            selectAll.indeterminate = selected.length > 0 && selected.length < ticketChecks.length;
        }
    }

    ticketChecks.forEach(function (check) {
        check.addEventListener("change", syncBulkBar);
        check.addEventListener("click", function (event) { event.stopPropagation(); });
    });
    if (selectAll) {
        selectAll.addEventListener("change", function () {
            ticketChecks.forEach(function (check) { check.checked = selectAll.checked; });
            syncBulkBar();
        });
    }

    var bulkApply = document.getElementById("bulkApply");
    if (bulkApply) {
        bulkApply.addEventListener("click", function () {
            var selected = selectedChecks();
            if (!selected.length) { toast("Selecciona al menos un ticket.", "error"); return; }
            var payload = { ids: selected.map(function (check) { return Number(check.value); }) };
            var assignee = document.getElementById("bulkAssignee");
            var tags = document.getElementById("bulkTags");
            if (assignee && assignee.value) payload.assigneeId = Number(assignee.value);
            if (tags && tags.value.trim()) payload.tags = tags.value.trim();
            if (payload.assigneeId == null && !payload.tags) {
                toast("Elige un responsable o escribe etiquetas para aplicar.", "error");
                return;
            }
            bulkApply.disabled = true;
            apiRequest("/api/tickets/bulk", { method: "POST", json: payload })
                .then(function (data) {
                    toast(data.message || "Tickets actualizados");
                    setTimeout(function () { window.location.reload(); }, 650);
                })
                .catch(function () {
                    toast("No se pudo aplicar la acción en lote.", "error");
                    bulkApply.disabled = false;
                });
        });
    }
    var bulkClear = document.getElementById("bulkClear");
    if (bulkClear) {
        bulkClear.addEventListener("click", function () {
            ticketChecks.forEach(function (check) { check.checked = false; });
            var assignee = document.getElementById("bulkAssignee");
            var tags = document.getElementById("bulkTags");
            if (assignee) assignee.value = "";
            if (tags) tags.value = "";
            syncBulkBar();
        });
    }
    syncBulkBar();

    /* --------------------------- drawer de vista previa ---------------------- */

    var drawer = document.getElementById("ticketDrawer");
    var drawerBody = document.getElementById("drawerBody");
    var drawerOpen = document.getElementById("drawerOpen");
    var drawerStart = document.getElementById("drawerStart");
    var drawerStop = document.getElementById("drawerStop");
    var drawerTicketId = null;

    function closeDrawer() {
        if (!drawer) return;
        drawer.hidden = true;
        body.classList.remove("modal-open");
        drawerTicketId = null;
    }

    function drawerRow(label, value) {
        return '<div><span>' + label + '</span><strong>' + escapeHtml(value || "—") + "</strong></div>";
    }

    function renderDrawer(ticket) {
        if (!drawerBody) return;
        var html = '<div class="drawer-badges">'
            + '<span class="status-pill status-' + escapeHtml(ticket.statusKey) + '">' + escapeHtml(ticket.statusLabel) + "</span>"
            + '<span class="priority priority-' + escapeHtml(ticket.priorityKey) + '"><i></i>'
            + escapeHtml(ticket.priorityLabel) + "</span></div>"
            + '<h3 class="drawer-ticket-title">' + escapeHtml(ticket.title) + "</h3>"
            + '<p class="drawer-description">' + escapeHtml(ticket.description) + "</p>"
            + '<div class="drawer-meta">' + drawerRow("Proyecto", ticket.projectName)
            + drawerRow("Responsable", ticket.assigneeName)
            + drawerRow("Cliente", ticket.client || "Interno")
            + drawerRow("SLA", ticket.dueLabel)
            + drawerRow("Tiempo invertido", ticket.timeSpentLabel)
            + drawerRow("Actualizado", ticket.updatedLabel) + "</div>";
        drawerBody.innerHTML = html;
        var drawerGithub = document.getElementById("drawerGithub");
        if (drawerGithub) {
            if (ticket.repositoryUrl) {
                drawerGithub.href = ticket.repositoryUrl;
                drawerGithub.hidden = false;
            } else {
                drawerGithub.href = "#";
                drawerGithub.hidden = true;
            }
        }
        if (drawerOpen) drawerOpen.href = ticket.url || ("/tickets/" + ticket.id);
        if (drawerStart) drawerStart.hidden = !ticket.canStartTimer;
        if (drawerStop) drawerStop.hidden = !ticket.canStopTimer;
    }

    document.querySelectorAll("[data-preview-ticket]").forEach(function (button) {
        button.addEventListener("click", function (event) {
            event.preventDefault();
            event.stopPropagation();
            if (!drawer || !drawerBody) return;
            drawerTicketId = button.dataset.previewId;
            var drawerGithubLoading = document.getElementById("drawerGithub");
            if (drawerGithubLoading) drawerGithubLoading.hidden = true;
            drawerBody.innerHTML = '<div class="drawer-loading">Cargando ticket…</div>';
            if (drawerOpen) drawerOpen.href = "/tickets/" + drawerTicketId;
            if (drawerStart) drawerStart.hidden = true;
            if (drawerStop) drawerStop.hidden = true;
            drawer.hidden = false;
            body.classList.add("modal-open");
            apiRequest("/api/tickets/" + drawerTicketId + "/preview")
                .then(function (ticket) {
                    if (drawerTicketId === button.dataset.previewId) renderDrawer(ticket);
                })
                .catch(function () { drawerBody.innerHTML = '<div class="drawer-loading">No se pudo cargar el ticket.</div>'; });
        });
    });
    document.querySelectorAll("[data-drawer-close]").forEach(function (button) {
        button.addEventListener("click", closeDrawer);
    });
    if (drawer) {
        drawer.addEventListener("mousedown", function (event) {
            if (event.target === drawer) closeDrawer();
        });
    }
    [drawerStart, drawerStop].forEach(function (button) {
        if (!button) return;
        button.addEventListener("click", function () {
            if (!drawerTicketId) return;
            var action = button === drawerStart ? "start" : "stop";
            button.disabled = true;
            apiRequest("/api/tickets/" + drawerTicketId + "/time/" + action, { method: "POST" })
                .then(function (data) {
                    toast(data.message || (action === "start" ? "Cronómetro iniciado" : "Cronómetro detenido"));
                    setTimeout(function () { window.location.reload(); }, 550);
                })
                .catch(function () { toast("No se pudo actualizar el cronómetro.", "error"); button.disabled = false; });
        });
    });

    /* ---------------------- sugerencias de duplicados ------------------------ */

    var ticketTitleInput = document.getElementById("ticketTitle");
    var duplicateSuggestions = document.getElementById("duplicateSuggestions");
    var duplicateTimer = null;
    if (ticketTitleInput && duplicateSuggestions) {
        ticketTitleInput.addEventListener("input", function () {
            clearTimeout(duplicateTimer);
            var title = ticketTitleInput.value.trim();
            if (title.length < 8) { duplicateSuggestions.hidden = true; duplicateSuggestions.innerHTML = ""; return; }
            duplicateTimer = setTimeout(function () {
                var words = title.toLowerCase().split(/\s+/).filter(function (word) { return word.length > 3; }).slice(0, 3);
                if (!words.length) return;
                fetch("/api/search?q=" + encodeURIComponent(words.join(" ")), { headers: { "Accept": "application/json" } })
                    .then(function (response) { return response.json(); })
                    .then(function (result) {
                        var candidates = (result.tickets || []).slice(0, 3);
                        if (!candidates.length) { duplicateSuggestions.hidden = true; duplicateSuggestions.innerHTML = ""; return; }
                        var html = '<div class="dup-suggest-head">' + icon("copy")
                            + ' Posibles duplicados · revisa antes de crear</div>';
                        candidates.forEach(function (item) {
                            html += '<a href="' + escapeHtml(item.url) + '" target="_blank" rel="noopener">'
                                + '<span class="dup-suggest-badge">' + escapeHtml(item.badge || "Ticket") + "</span>"
                                + '<span>' + escapeHtml(item.title) + "</span>" + icon("external") + "</a>";
                        });
                        duplicateSuggestions.innerHTML = html;
                        duplicateSuggestions.hidden = false;
                    })
                    .catch(function () { duplicateSuggestions.hidden = true; });
            }, 280);
        });
    }

    /* ------------------------- mini-reproductor global ----------------------- */

    var miniPlayer = document.getElementById("miniPlayer");
    if (miniPlayer) {
        var miniTime = document.getElementById("miniPlayerTime");
        var miniStart = Number(miniPlayer.dataset.startMillis || 0);
        var miniBaseSeconds = miniPlayer.dataset.spentSeconds != null
            ? Number(miniPlayer.dataset.spentSeconds || 0)
            : Number(miniPlayer.dataset.spentMinutes || 0) * 60;
        function tickMiniPlayer() {
            if (!miniTime || !miniStart) return;
            var total = miniBaseSeconds + Math.max(0, Math.floor((Date.now() - miniStart) / 1000));
            var hours = Math.floor(total / 3600);
            var minutes = Math.floor((total % 3600) / 60);
            var seconds = total % 60;
            miniTime.textContent = (hours > 0 ? hours + "h " : "") + minutes + "m " + seconds + "s";
        }
        tickMiniPlayer();
        setInterval(tickMiniPlayer, 1000);
    }

    /* ------------------ SLA en vivo y acciones rápidas de lista -------------- */

    function formatSlaCountdown(millis) {
        var abs = Math.abs(millis);
        var hours = Math.floor(abs / 3600000);
        var minutes = Math.floor((abs % 3600000) / 60000);
        if (hours >= 24) {
            return Math.floor(hours / 24) + "d " + (hours % 24) + "h";
        }
        return hours + "h " + minutes + "m";
    }

    var liveSlaNodes = Array.prototype.slice.call(document.querySelectorAll("[data-sla-due]"));
    function tickLiveSla() {
        if (!liveSlaNodes.length) return;
        var now = Date.now();
        liveSlaNodes.forEach(function (node) {
            var due = Number(node.getAttribute("data-sla-due") || 0);
            if (!due) return;
            var label = node.querySelector("span:last-child");
            if (!label) return;
            var remaining = due - now;
            var text = remaining < 0
                ? "Venció " + formatSlaCountdown(remaining)
                : "Vence en " + formatSlaCountdown(remaining);
            if (label.textContent !== text) label.textContent = text;
            node.classList.remove("sla-live-ok", "sla-live-warn", "sla-live-danger", "sla-live-breached");
            if (remaining < 0) node.classList.add("sla-live-breached");
            else if (remaining < 2 * 3600000) node.classList.add("sla-live-danger");
            else if (remaining < 8 * 3600000) node.classList.add("sla-live-warn");
            else node.classList.add("sla-live-ok");
        });
    }
    if (liveSlaNodes.length) {
        tickLiveSla();
        setInterval(tickLiveSla, 1000);
    }

    function cellText(cell) {
        return (cell ? (cell.innerText || cell.textContent) : "").replace(/\s+/g, " ").trim();
    }

    function csvCell(value) {
        return '"' + String(value == null ? "" : value).replace(/"/g, '""') + '"';
    }

    document.addEventListener("click", function (event) {
        var target = event.target;
        if (!target || target.nodeType === 3) target = target.parentNode;
        if (!target || !target.closest) return;

        var claim = target.closest("[data-claim-ticket]");
        if (claim) {
            event.preventDefault();
            var ctx = document.getElementById("commandContext");
            var currentUserId = ctx ? Number(ctx.dataset.currentUserId || 0) : 0;
            if (!currentUserId) {
                toast("No se pudo identificar tu usuario.", "error");
                return;
            }
            claim.disabled = true;
            apiRequest("/api/tickets/bulk", {
                method: "POST",
                json: { ids: [Number(claim.dataset.claimId)], assigneeId: currentUserId }
            }).then(function (data) {
                toast((claim.dataset.claimCode || "Ticket") + " asignado. " + (data.message || ""));
                setTimeout(function () { window.location.reload(); }, 500);
            }).catch(function () {
                toast("No se pudo asignar el ticket.", "error");
                claim.disabled = false;
            });
            return;
        }

        var exportButton = target.closest("#exportTicketsCsv");
        if (exportButton) {
            event.preventDefault();
            var rows = document.querySelectorAll(".data-table tbody tr");
            if (!rows.length) {
                toast("No hay tickets para exportar.", "error");
                return;
            }
            var lines = [["Código", "Título", "Proyecto", "Prioridad", "Estado",
                "Responsable", "SLA", "Actualizado"].map(csvCell).join(",")];
            rows.forEach(function (row) {
                var cells = row.querySelectorAll("td");
                if (cells.length < 9) return;
                lines.push([cellText(cells[1]), cellText(cells[2]), cellText(cells[3]),
                    cellText(cells[4]), cellText(cells[5]), cellText(cells[6]),
                    cellText(cells[7]), cellText(cells[8])].map(csvCell).join(","));
            });
            var blob = new Blob(["\ufeff" + lines.join("\r\n")], { type: "text/csv;charset=utf-8" });
            var url = URL.createObjectURL(blob);
            var link = document.createElement("a");
            link.href = url;
            link.download = "tickets-devdesk-" + new Date().toISOString().slice(0, 10) + ".csv";
            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);
            setTimeout(function () { URL.revokeObjectURL(url); }, 1000);
            toast("CSV descargado con " + (lines.length - 1) + " tickets");
        }
    });

    /* ------------------------------- presencia ------------------------------- */

    // Mantiene el estado "en línea" mientras la pestaña siga abierta.
    function pingPresence() {
        fetch("/presence/ping", { cache: "no-store", headers: { "X-Requested-With": "fetch" } })
            .catch(function () { /* sin conexión: se reintenta en el próximo ciclo */ });
    }
    pingPresence();
    setInterval(pingPresence, 300000);

    /* ------------------- filtros y buscador de plantillas -------------------- */

    var templateGrid = document.getElementById("templateGrid");
    if (templateGrid) {
        var templateCards = Array.prototype.slice.call(templateGrid.querySelectorAll(".template-card"));
        var templateSearch = document.getElementById("templateSearch");
        var templateEmpty = document.getElementById("templateEmpty");
        var templateVisibleCount = document.getElementById("templateVisibleCount");
        var templateFilterButtons = Array.prototype.slice.call(
            document.querySelectorAll("[data-template-filter]"));
        var activeTemplateFilter = "all";

        function applyTemplateFilters() {
            var term = templateSearch ? templateSearch.value.trim().toLowerCase() : "";
            var visible = 0;
            templateCards.forEach(function (card) {
                var matchesCategory = activeTemplateFilter === "all"
                    || card.dataset.templateCategory === activeTemplateFilter;
                var searchText = (card.dataset.templateSearch || "").toLowerCase();
                var matchesTerm = !term || searchText.indexOf(term) !== -1;
                var show = matchesCategory && matchesTerm;
                card.hidden = !show;
                if (show) visible++;
            });
            if (templateEmpty) templateEmpty.hidden = visible !== 0;
            if (templateVisibleCount) {
                templateVisibleCount.textContent = visible + " disponible" + (visible === 1 ? "" : "s");
            }
        }

        templateFilterButtons.forEach(function (button) {
            button.addEventListener("click", function () {
                activeTemplateFilter = button.dataset.templateFilter || "all";
                templateFilterButtons.forEach(function (other) {
                    var active = other === button;
                    other.classList.toggle("active", active);
                    other.setAttribute("aria-pressed", active ? "true" : "false");
                });
                applyTemplateFilters();
            });
        });

        if (templateSearch) templateSearch.addEventListener("input", applyTemplateFilters);
        applyTemplateFilters();
    }
})();
