<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><c:set var="judul" value="Kartu Rencana Studi"/>
<%@ include file="kepala.jspf" %>
<h1>Kartu Rencana Studi</h1>
<form class="bar" method="get">
  <c:if test="${aktor.peran eq 'PENGURUS_AKADEMIK'}">
    <label>Mahasiswa<select name="mahasiswa" required><option value="">Pilih mahasiswa</option>
    <c:forEach var="m" items="${mahasiswa}"><option value="${fn:escapeXml(m.id)}" ${m.id eq param.mahasiswa ? 'selected' : ''}><c:out value="${m.nama}"/> · <c:out value="${m.nomor}"/></option>
    </c:forEach></select>
    </label>
  </c:if>
  <label>Semester<input name="semester" list="semester" maxlength="48" value="${fn:escapeXml(param.semester)}" placeholder="2026/2027-Ganjil" required>
  </label>
  <datalist id="semester">
  <c:forEach var="s" items="${periode}"><option value="${fn:escapeXml(s)}"></option>
  </c:forEach></datalist><button>Buka KRS</button>
</form>
<c:if test="${dicari}">
  <c:choose>
    <c:when test="${empty krs}">
      <section class="panel">
        <h2>KRS belum tersedia</h2>
        <p>Buat KRS untuk semester <c:out value="${param.semester}"/>.</p>
        <form method="post">
          <%@ include file="token.jspf" %>
          <%@ include file="krs-pilihan.jspf" %><button name="aksi" value="buat">Buat KRS</button>
        </form>
      </section>
    </c:when>
    <c:otherwise>
      <section class="panel">
        <h2>Semester <c:out value="${krs.semester}"/>
        </h2><p><strong>${krs.hitungTotalSKS()} SKS diambil</strong> · ${krs.terkunci ? 'KRS terkunci' : 'KRS terbuka'}</p>
        <c:if test="${not empty krs.pilihan}">
          <div class="scroll">
            <table>
              <thead>
                <tr><th>Kode</th><th>Mata kuliah</th><th>SKS</th>
                  <c:if test="${not krs.terkunci}"><th>Pilihan</th>
                  </c:if>
                </tr>
              </thead>
              <tbody>
                <c:forEach items="${krs.pilihan}" var="m">
                  <tr><td><c:out value="${m.kode()}"/></td><td><c:out value="${m.nama()}"/></td><td>${m.sks()}</td>
                    <c:if test="${not krs.terkunci}"><td>
                      <form method="post">
                        <%@ include file="token.jspf" %>
                        <%@ include file="krs-pilihan.jspf" %><input type="hidden" name="kode" value="${fn:escapeXml(m.kode())}"><button class="quiet" name="aksi" value="batal">Batalkan</button>
                      </form></td>
                    </c:if>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:if>
        <c:if test="${empty krs.pilihan}"><p>Belum ada mata kuliah yang diambil.</p>
        </c:if>
      </section>
      <c:if test="${not krs.terkunci}">
        <c:choose>
          <c:when test="${empty tersedia}"><p>Belum ada mata kuliah lain dengan dosen pengampu yang bisa ditambahkan.</p>
          </c:when>
          <c:otherwise>
            <form method="post" class="bar">
              <%@ include file="token.jspf" %>
              <%@ include file="krs-pilihan.jspf" %>
              <label>Mata kuliah tersedia<select name="kode" required>
              <c:forEach items="${tersedia}" var="m"><option value="${fn:escapeXml(m.kode())}"><c:out value="${m.kode()}"/> · <c:out value="${m.nama()}"/> · ${m.sks()} SKS</option>
              </c:forEach></select>
              </label>
              <button name="aksi" value="tambah">Tambah ke KRS</button>
            </form>
          </c:otherwise>
        </c:choose>
      </c:if>
    </c:otherwise>
  </c:choose>
</c:if>
<%@ include file="kaki.jspf" %>
