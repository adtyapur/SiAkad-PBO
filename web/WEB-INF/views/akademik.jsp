<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><c:set var="judul" value="${katalog ? 'Katalog mata kuliah' : 'Data pengguna'}"/>
<%@ include file="kepala.jspf" %>
<p class="eyebrow">Pengurus akademik</p>
<h1><c:out value="${judul}"/>
</h1>
<c:if test="${not empty kodeAktivasi}">
  <div class="notice"><strong>Kode aktivasi baru</strong> <code><c:out value="${kodeAktivasi}"/></code><br>Salin kode ini dan berikan kepada pemilik profil.</div>
</c:if>
<form class="bar" method="get"><input type="hidden" name="tab" value="${katalog?'katalog':'profil'}">
  <label>Cari <c:out value="${katalog?'mata kuliah':'profil'}"/><input name="q" value="${fn:escapeXml(param.q)}">
  </label><button>Cari</button>
</form>
<c:choose>
  <c:when test="${katalog}">
    <details class="panel">
      <summary>Tambah mata kuliah</summary>
      <form method="post" class="grid">
        <%@ include file="token.jspf" %>
        <label>Kode<input name="kode" maxlength="48" required>
        </label>
        <label>Nama mata kuliah<input name="nama" maxlength="120" required>
        </label>
        <label>SKS<input type="number" name="sks" min="1" required>
        </label>
        <label>Pengampu<select name="dosen"><option value="">Belum ditetapkan</option>
        <c:forEach items="${dosen}" var="d"><option value="${fn:escapeXml(d.id)}"><c:out value="${d.nama}"/></option>
        </c:forEach></select>
        </label>
        <button name="aksi" value="mk-baru">Simpan mata kuliah</button>
      </form>
    </details>
    <c:if test="${empty mataKuliah}"><p>Belum ada mata kuliah yang cocok.</p>
    </c:if>
    <c:forEach items="${mataKuliah}" var="m">
      <details class="panel">
        <summary><c:out value="${m.kode()}"/> · <c:out value="${m.nama()}"/> <small>· ${m.sks()} SKS</small>
        </summary>
        <form class="grid" method="post">
          <%@ include file="token.jspf" %><input type="hidden" name="kode" value="${fn:escapeXml(m.kode())}">
          <label>Nama mata kuliah<input name="nama" value="${fn:escapeXml(m.nama())}" required>
          </label>
          <label>SKS<input type="number" name="sks" min="1" value="${m.sks()}" required>
          </label>
          <label>Pengampu<select name="dosen"><option value="">Belum ditetapkan</option>
          <c:forEach items="${dosen}" var="d"><option value="${fn:escapeXml(d.id)}" ${d.id eq m.dosenId() ? 'selected' : ''}><c:out value="${d.nama}"/></option>
          </c:forEach></select>
          </label>
          <div class="actions"><button name="aksi" value="mk-edit">Simpan perubahan</button><button class="danger" name="aksi" value="mk-hapus" formnovalidate>Hapus mata kuliah</button>
          </div>
        </form>
      </details>
    </c:forEach>
  </c:when>
  <c:otherwise>
    <details class="panel">
      <summary>Tambah profil</summary>
      <form method="post" class="grid">
        <%@ include file="token.jspf" %>
        <label>ID profil<input name="id" maxlength="48" required>
        </label>
        <label>Nama lengkap<input name="nama" maxlength="120" required>
        </label>
        <label>Email<input name="email" type="email" maxlength="190" required>
        </label>
        <label>Peran<select name="peran" required><option value="MAHASISWA">Mahasiswa</option><option value="DOSEN">Dosen</option><option value="PENGURUS_AKADEMIK">Pengurus Akademik</option></select>
        </label>
        <label>NIM, NIDN, atau nomor petugas<input name="nomor" maxlength="48" required>
        </label>
        <label>Program studi (mahasiswa)<input name="prodi" maxlength="120">
        </label>
        <button name="aksi" value="profil-baru">Simpan profil</button>
      </form>
    </details>
    <c:if test="${empty profil}"><p>Belum ada profil yang cocok.</p>
    </c:if>
    <c:forEach items="${profil}" var="u">
      <details class="panel">
        <summary><c:out value="${u.nama}"/> <small>· <c:out value="${u.peran.label}"/> · <c:out value="${u.nomor}"/></small>
        </summary>
        <p>ID <c:out value="${u.id}"/>
        <c:if test="${not empty u.programStudi}"> · <c:out value="${u.programStudi}"/>
        </c:if></p>
        <form method="post" class="grid">
          <%@ include file="token.jspf" %><input type="hidden" name="id" value="${fn:escapeXml(u.id)}">
          <label>Nama<input name="nama" value="${fn:escapeXml(u.nama)}" required>
          </label>
          <label>Email<input type="email" name="email" value="${fn:escapeXml(u.email)}" required>
          </label>
          <div class="actions"><button name="aksi" value="profil-edit">Simpan perubahan</button><button class="quiet" name="aksi" value="kode" formnovalidate>Terbitkan kode aktivasi</button>
            <button class="danger" name="aksi" value="profil-hapus" formnovalidate>Hapus profil</button>
          </div>
        </form>
      </details>
    </c:forEach>
  </c:otherwise>
</c:choose>
<%@ include file="kaki.jspf" %>
