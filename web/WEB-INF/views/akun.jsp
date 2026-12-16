<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><c:set var="judul" value="${daftar ? 'Registrasi akun' : 'Masuk'}"/>
<%@ include file="kepala.jspf" %>
<section class="auth">
  <h1><c:out value="${judul}"/>
  </h1>
  <c:choose>
    <c:when test="${daftar}"><p>Gunakan email, peran, dan kode aktivasi dari pengurus akademik.</p>
    </c:when>
    <c:otherwise><p>Masuk dengan akun akademik Anda untuk membuka menu sesuai peran.</p>
    </c:otherwise>
  </c:choose>
  <form method="post" action="<c:url value='/akun'/>" class="stack">
    <%@ include file="token.jspf" %>
    <label>Email<input type="email" name="email" autocomplete="username" maxlength="190" required>
    </label>
    <label>Kata sandi<input type="password" name="sandi" autocomplete="${daftar ? 'new-password' : 'current-password'}" maxlength="128" required>
    </label>
    <c:if test="${daftar}"><small>Gunakan minimal 8 karakter.</small>
      <label>Peran<select name="peran" required><option value="">Pilih peran</option><option value="MAHASISWA">Mahasiswa</option><option value="DOSEN">Dosen</option><option value="PENGURUS_AKADEMIK">Pengurus Akademik</option></select>
      </label>
      <label>Kode aktivasi<input name="kode" autocomplete="off" required>
      </label>
    </c:if>
    <button name="aksi" value="${daftar ? 'daftar' : 'login'}">${daftar ? 'Aktifkan akun' : 'Masuk'}</button>
  </form>
  <div class="after">
    <c:choose>
      <c:when test="${daftar}"><a href="<c:url value='/akun'/>">Sudah punya akun? Masuk</a>
      </c:when>
      <c:otherwise><a href="<c:url value='/akun?mode=daftar'/>">Belum punya akun? Daftar</a>
      </c:otherwise>
    </c:choose>
  </div>
</section>
<%@ include file="kaki.jspf" %>
