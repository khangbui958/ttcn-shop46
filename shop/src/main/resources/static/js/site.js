/* =====================================================================
   site.js – lớp dùng chung của giao diện, nói chuyện với backend Spring Boot.
   - Mọi dữ liệu (sản phẩm, giỏ hàng, người dùng, đơn hàng) lấy từ /api/...
   - Đăng nhập bằng session cookie (JSESSIONID), trình duyệt tự gửi kèm.
   - Các trang chờ `tv2Ready` rồi mới vẽ giao diện.
   ===================================================================== */

const tv2CategoryNamesVi = {
  pants: "Quần dài",
  t_shirt: "Áo thun",
  top: "Áo kiểu khác",
  jacket: "Áo khoác",
  shirt: "Áo sơ mi",
  dress: "Váy liền/đầm",
  hoodie: "Áo hoodie",
  shorts: "Quần short",
  sweater: "Áo len",
  skirt: "Chân váy",
  bag: "Túi",
  cardigan: "Áo cardigan",
  hat: "Mũ",
  vest: "Áo vest/ghi-lê",
  scarf: "Khăn"
};

// Giao diện dùng PENDING/SHIPPED/COMPLETED, backend dùng NEW/SHIPPING/DONE
const tv2StatusUiToApi = {
  PENDING: "NEW",
  CONFIRMED: "CONFIRMED",
  SHIPPED: "SHIPPING",
  COMPLETED: "DONE",
  CANCELLED: "CANCELLED"
};
const tv2StatusApiToUi = Object.fromEntries(
  Object.entries(tv2StatusUiToApi).map(([ui, api]) => [api, ui])
);

// Bộ nhớ đệm để các trang vẽ đồng bộ sau khi tv2Ready xong
const tv2State = { user: null, products: [], cart: [], loadError: "" };

const tv2FallbackImg =
  "data:image/svg+xml;charset=UTF-8," +
  encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" width="120" height="150" viewBox="0 0 120 150">' +
      '<rect width="120" height="150" fill="#eef6fc"/>' +
      '<text x="50%" y="50%" dominant-baseline="middle" text-anchor="middle" fill="#2b7cb3" font-size="13" font-family="Arial">Ảnh SP</text></svg>'
  );

/* ---------------------------------------------------------------- tiện ích */

function getCategoryViName(categoryCode) {
  const key = String(categoryCode || "").trim().toLowerCase();
  return tv2CategoryNamesVi[key] || categoryCode || "";
}

function formatVnd(amount) {
  const num = Number(amount || 0);
  if (Number.isNaN(num)) return "0 đ";
  return `${Math.round(num).toLocaleString("vi-VN")} đ`;
}
const formatCurrencyVnd = formatVnd;

function formatDateTime(value) {
  if (!value) return "-";
  const d = new Date(value);
  return Number.isNaN(d.getTime()) ? String(value) : d.toLocaleString("vi-VN");
}

function escapeSiteHtml(value) {
  return String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function showAlertIn(boxId, type, text) {
  const box = document.getElementById(boxId);
  if (!box) return;
  const cls = type === "error" ? "is-error" : "is-success";
  box.innerHTML = `<div class="ui-alert-banner ${cls}">${escapeSiteHtml(text)}</div>`;
}

/* Gọi API: trả JSON, lỗi thì ném Error có .status và .message lấy từ {"message": "..."} */
async function apiRequest(method, url, body) {
  const options = { method, credentials: "same-origin", headers: {} };
  if (body instanceof FormData) {
    options.body = body;
  } else if (body !== undefined) {
    options.headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(body);
  }
  let res;
  try {
    res = await fetch(url, options);
  } catch (e) {
    const err = new Error("Không kết nối được máy chủ. Hãy kiểm tra backend đã chạy chưa.");
    err.status = 0;
    throw err;
  }
  const text = await res.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch (e) {
    data = null;
  }
  if (!res.ok) {
    const err = new Error((data && data.message) || `Lỗi ${res.status}`);
    err.status = res.status;
    throw err;
  }
  return data;
}

/* ------------------------------------------------- đổi dữ liệu backend -> giao diện */

function hexToColorName(hex) {
  let h = String(hex || "").replace("#", "").trim();
  if (h.length === 3) h = h.split("").map((c) => c + c).join("");
  if (!/^[0-9a-fA-F]{6}$/.test(h)) return "";
  const r = parseInt(h.slice(0, 2), 16) / 255;
  const g = parseInt(h.slice(2, 4), 16) / 255;
  const b = parseInt(h.slice(4, 6), 16) / 255;
  const max = Math.max(r, g, b);
  const min = Math.min(r, g, b);
  const l = (max + min) / 2;
  const d = max - min;
  const s = d === 0 ? 0 : d / (1 - Math.abs(2 * l - 1));
  let hue = 0;
  if (d !== 0) {
    if (max === r) hue = ((g - b) / d) % 6;
    else if (max === g) hue = (b - r) / d + 2;
    else hue = (r - g) / d + 4;
    hue *= 60;
    if (hue < 0) hue += 360;
  }
  if (l < 0.12) return "black";
  if (l > 0.93) return "white";
  if (s < 0.12) return l < 0.75 ? "gray" : "white";
  if (hue >= 330 || hue < 15) return l > 0.72 ? "pink" : "red";
  if (hue < 65) return l > 0.62 || s < 0.45 ? "beige" : "brown";
  if (hue < 170) return "green";
  if (hue < 260) return "blue";
  return "purple";
}

// Backend lưu mã màu (#1F3A5F) hoặc tên màu do admin nhập (white); giao diện lọc theo tên màu
function colorNameOf(value) {
  const s = String(value || "").trim();
  if (!s) return "";
  return s.startsWith("#") ? hexToColorName(s) : s.toLowerCase();
}

function toUiProduct(p) {
  const stock = Number(p.stock || 0);
  return {
    id: p.id,
    productName: p.name || "",
    categoryCode: (p.category && p.category.categoryCode) || "",
    dominantColor: colorNameOf(p.dominantColor),
    price: Number(p.price || 0),
    stockQuantity: stock,
    status: p.active === false ? "HIDDEN" : stock <= 0 ? "OUT_OF_STOCK" : "ACTIVE",
    imageUrl: p.imageUrl || "",
    description: p.description || ""
  };
}

function toUiUser(u) {
  return {
    id: u.id,
    fullName: u.fullName || "",
    email: u.email || "",
    phone: u.phone || "",
    address: u.address || "",
    role: u.role || "USER"
  };
}

function toUiCartItem(ci) {
  const p = ci.product || {};
  return {
    id: ci.id, // id dòng giỏ hàng (dùng cho PUT/DELETE)
    productId: p.id,
    productName: p.name || "",
    categoryCode: (p.category && p.category.categoryCode) || "",
    dominantColor: colorNameOf(p.dominantColor),
    price: Number(p.price || 0),
    imageUrl: p.imageUrl || "",
    quantity: Number(ci.quantity || 0)
  };
}

function toUiOrder(o) {
  return {
    orderId: o.id,
    createdAt: formatDateTime(o.createdAt),
    receiverName: o.receiverName || "",
    receiverPhone: o.phone || "",
    receiverAddress: o.shippingAddress || "",
    paymentMethod: o.paymentMethod || "COD",
    note: o.note || "",
    totalAmount: Number(o.totalAmount || 0),
    status: tv2StatusApiToUi[o.status] || o.status || "PENDING",
    customerEmail: (o.user && o.user.email) || "",
    items: (o.items || []).map((i) => {
      const p = i.product || {};
      return {
        productId: p.id,
        productName: p.name || "",
        categoryCode: (p.category && p.category.categoryCode) || "",
        dominantColor: colorNameOf(p.dominantColor),
        price: Number(i.unitPrice || 0),
        imageUrl: p.imageUrl || "",
        quantity: Number(i.quantity || 0)
      };
    })
  };
}

/* ----------------------------------------------------------- nạp dữ liệu ban đầu */

function isCurrentPageAdmin() {
  return window.location.pathname.toLowerCase().startsWith("/admin");
}

function applyCart(cartResponse) {
  const items = cartResponse && Array.isArray(cartResponse.items) ? cartResponse.items : [];
  tv2State.cart = items.map(toUiCartItem);
  updateCartBadgeCount();
}

async function tv2ReloadProducts() {
  // Trang quản trị sản phẩm cần cả sản phẩm đang ẩn
  const wantAll = window.location.pathname.toLowerCase().startsWith("/admin/products") && isTv2AdminUser();
  const list = await apiRequest("GET", wantAll ? "/api/admin/products" : "/api/products");
  tv2State.products = (Array.isArray(list) ? list : []).map(toUiProduct);
}

async function tv2LoadAll() {
  try {
    tv2State.user = toUiUser(await apiRequest("GET", "/api/auth/me"));
  } catch (e) {
    tv2State.user = null; // chưa đăng nhập
  }
  try {
    await tv2ReloadProducts();
  } catch (e) {
    tv2State.products = [];
    tv2State.loadError = e.message;
  }
  if (tv2State.user) {
    try {
      applyCart(await apiRequest("GET", "/api/cart"));
    } catch (e) {
      tv2State.cart = [];
    }
  }
}

const tv2Ready = tv2LoadAll();

/* ------------------------------------------------------------- sản phẩm & giỏ hàng */

function loadProducts() {
  return [...tv2State.products];
}

function loadCart() {
  return [...tv2State.cart];
}

function getCartTotalQuantity() {
  return tv2State.cart.reduce((sum, item) => sum + Math.max(0, Number(item.quantity || 0)), 0);
}

function updateCartBadgeCount() {
  const totalQty = getCartTotalQuantity();
  document.querySelectorAll("[data-cart-count]").forEach((el) => {
    el.textContent = String(totalQty);
  });
}

async function addItemToCart(productId, quantity = 1) {
  if (!tv2State.user) {
    return { ok: false, needLogin: true, message: "Vui lòng đăng nhập để thêm sản phẩm vào giỏ hàng." };
  }
  const qty = Math.max(1, Number(quantity || 1));
  const product = tv2State.products.find((p) => String(p.id) === String(productId));
  try {
    applyCart(await apiRequest("POST", "/api/cart/items", { productId: Number(productId), quantity: qty }));
    return { ok: true, message: `Đã thêm "${product ? product.productName : "sản phẩm"}" vào giỏ hàng.` };
  } catch (e) {
    return { ok: false, message: e.message };
  }
}
const addToCart = addItemToCart;

// Gợi ý: cùng loại, ưu tiên cùng màu
function rankSuggestionsByCategoryAndColor(categoryCode, dominantColor) {
  const cat = String(categoryCode || "").toLowerCase();
  const color = String(dominantColor || "").toLowerCase();
  return tv2State.products
    .filter((p) => p.status !== "HIDDEN" && String(p.categoryCode || "").toLowerCase() === cat)
    .sort((a, b) => {
      const am = String(a.dominantColor || "").toLowerCase() === color ? 1 : 0;
      const bm = String(b.dominantColor || "").toLowerCase() === color ? 1 : 0;
      return bm - am;
    })
    .slice(0, 8);
}

function buildProductCardHtml(product, detailBasePath = "/product-detail") {
  const safeId = encodeURIComponent(String(product.id ?? ""));
  const detailUrl = `${detailBasePath}?id=${safeId}`;
  const name = escapeSiteHtml(product.productName || "Sản phẩm");
  const catCode = escapeSiteHtml(product.categoryCode || "");
  const catVi = escapeSiteHtml(getCategoryViName(product.categoryCode));
  const color = escapeSiteHtml(product.dominantColor || "");
  const priceText = escapeSiteHtml(formatVnd(product.price || 0));
  const imgSrc = escapeSiteHtml(product.imageUrl || "");
  const soldOut = product.status === "OUT_OF_STOCK";

  const imageBlock = imgSrc
    ? `<img src="${imgSrc}" alt="${name}" class="product-card-img" onerror="this.style.display='none'; this.nextElementSibling.style.display='flex';" />
       <div class="product-card-img-placeholder" style="display:none;">Chưa có ảnh</div>`
    : `<div class="product-card-img-placeholder">Chưa có ảnh</div>`;

  return `
    <article class="product-card">
      <a href="${detailUrl}" class="product-card-img-wrap">
        ${imageBlock}
      </a>
      <div class="product-card-body">
        <div class="product-card-meta">
          <span class="badge-category">${catCode}${catVi ? ` · ${catVi}` : ""}</span>
          ${color ? `<span class="badge-color">${color}</span>` : ""}
        </div>
        <h3 class="product-card-title">
          <a href="${detailUrl}">${name}</a>
        </h3>
        <div class="product-card-price">${priceText}</div>
        <div class="product-card-actions">
          <a href="${detailUrl}" class="btn btn-sm btn-outline-primary flex-fill">Chi tiết</a>
          <button type="button" class="btn btn-sm btn-primary flex-fill" ${soldOut ? "disabled" : ""} onclick="onQuickAddToCart('${escapeSiteHtml(product.id)}')">
            ${soldOut ? "Hết hàng" : "+ Giỏ"}
          </button>
        </div>
      </div>
    </article>
  `;
}

async function onQuickAddToCart(productId) {
  const res = await addItemToCart(productId, 1);
  const boxId = ["homeAlertBox", "searchAlertBox", "imageSearchAlertBox"].find((id) => document.getElementById(id));
  if (boxId) {
    showAlertIn(boxId, res.ok ? "success" : "error", res.message);
  } else if (!res.ok) {
    alert(res.message);
  }
}

/* --------------------------------------------------------------- tìm kiếm trên header */

function goHomeSearch(event) {
  event.preventDefault();
  const input = document.getElementById("topSearchInput");
  const q = input ? input.value.trim() : "";
  window.location.href = q ? `/?q=${encodeURIComponent(q)}` : "/";
}
const onDetailSearchSubmit = goHomeSearch;
const onCartSearchSubmit = goHomeSearch;
const onCheckoutSearchSubmit = goHomeSearch;
const onProfileSearchSubmit = goHomeSearch;
const onOrderDetailSearchSubmit = goHomeSearch;
const onLoginSearchSubmit = goHomeSearch;

/* ------------------------------------------------------------ người dùng & phân quyền */

function getActiveTv2User() {
  return tv2State.user;
}

function isTv2AdminUser(user = tv2State.user) {
  return !!user && String(user.role || "").trim().toUpperCase() === "ADMIN";
}

async function logoutTv2User() {
  try {
    await apiRequest("POST", "/api/auth/logout");
  } catch (e) {
    // dù lỗi vẫn coi như đã thoát phía giao diện
  }
  tv2State.user = null;
  tv2State.cart = [];
  window.location.href = "/login";
}

function syncHeaderAuthState() {
  const activeUser = getActiveTv2User();
  const isAdmin = isTv2AdminUser(activeUser);

  document.querySelectorAll(".shop-top-links").forEach((container) => {
    container.querySelectorAll("[data-auth-session]").forEach((el) => el.remove());
    const links = Array.from(container.querySelectorAll("a"));
    const hrefOf = (a) => (a.getAttribute("href") || "").toLowerCase();
    const textOf = (a) => (a.textContent || "").trim().toLowerCase();

    const loginLinks = links.filter((a) => hrefOf(a).includes("login") || textOf(a) === "đăng nhập" || textOf(a) === "tài khoản");
    const profileLinks = links.filter(
      (a) => hrefOf(a).includes("profile") || textOf(a) === "hồ sơ" || textOf(a).startsWith("hồ sơ (")
    );
    const adminLinks = links.filter((a) => hrefOf(a).includes("/admin/") || textOf(a) === "quản trị");

    adminLinks.forEach((a) => a.classList.toggle("d-none", !isAdmin));

    if (activeUser) {
      loginLinks.forEach((a) => a.classList.add("d-none"));
      profileLinks.forEach((a) => a.classList.add("d-none"));

      const profileLink = document.createElement("a");
      profileLink.href = "/user/profile";
      profileLink.className = "shop-top-link fw-bold";
      profileLink.setAttribute("data-auth-session", "true");
      profileLink.textContent = `Hồ sơ (${activeUser.fullName || activeUser.email})`;

      const logoutLink = document.createElement("a");
      logoutLink.href = "#logout";
      logoutLink.className = "shop-top-link";
      logoutLink.setAttribute("data-auth-session", "true");
      logoutLink.textContent = "Đăng xuất";
      logoutLink.addEventListener("click", (event) => {
        event.preventDefault();
        logoutTv2User();
      });

      container.appendChild(profileLink);
      container.appendChild(logoutLink);
    } else {
      profileLinks.forEach((a) => a.classList.add("d-none"));
      loginLinks.forEach((a) => a.classList.remove("d-none"));
    }
  });
}

// Chặn bấm vào link admin khi không phải admin (server cũng chặn, đây chỉ để báo thân thiện)
document.addEventListener("click", (event) => {
  const link = event.target.closest("a");
  if (!link) return;
  const href = (link.getAttribute("href") || "").toLowerCase();
  if (href.startsWith("/admin") && tv2State.user !== null && !isTv2AdminUser()) {
    event.preventDefault();
    alert("Tài khoản hiện tại không có quyền quản trị.");
  }
});

// Ảnh lỗi (chưa có file) thì thay bằng ảnh mặc định, trừ ảnh trong thẻ sản phẩm (tự có placeholder)
document.addEventListener(
  "error",
  (event) => {
    const el = event.target;
    if (el && el.tagName === "IMG" && !el.dataset.fallbackApplied && el.src !== tv2FallbackImg) {
      el.dataset.fallbackApplied = "1";
      el.src = tv2FallbackImg;
    }
  },
  true
);

tv2Ready.then(() => {
  if (isCurrentPageAdmin() && !isTv2AdminUser()) {
    window.location.replace("/login?redirect=admin");
    return;
  }
  updateCartBadgeCount();
  syncHeaderAuthState();
});
