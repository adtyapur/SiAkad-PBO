<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><c:set var="judul" value="Hasil studi"/>
<%@ include file="kepala.jspf" %>
<p class="eyebrow">Mahasiswa</p>
<h1>Hasil studi</h1>
<form method="get" class="bar">
  <label>Semester<input name="semester" list="semester" maxlength="48" value="${fn:escapeXml(param.semester)}" placeholder="2026/2027-Ganjil" required>
  </label>
  <datalist id="semester">
  <c:forEach items="${periode}" var="s"><option value="${fn:escapeXml(s)}"></option>
  </c:forEach></datalist><button>Lihat rekap</button>
</form>
<c:if test="${not empty rekap}">
  <section class="panel">
    <h2>Semester <c:out value="${rekap.semester()}"/>
    </h2>
    <div class="metrics">
      <div><span>SKS yang dinilai</span><strong>${rekap.hitungTotalSKS()}</strong>
      </div>
      <div><span>Indeks Prestasi Semester</span><strong><c:out value="${rekap.ipsTampil}"/></strong>
      </div>
    </div>
    <c:choose>
      <c:when test="${empty rekap.daftarNilai()}"><p>Belum ada nilai pada semester ini.</p>
      </c:when>
      <c:otherwise>
        <div class="scroll">
          <table>
            <thead>
              <tr><th>Mata kuliah</th><th>SKS</th><th>Angka</th><th>Huruf</th><th>Bobot</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="n" items="${rekap.daftarNilai()}">
                <tr><td><c:out value="${n.nama()}"/></td><td>${n.sks()}</td><td>${n.angka()}</td><td>${n.nilaiHuruf}</td><td>${n.bobot}</td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:otherwise>
    </c:choose>
  </section>
</c:if>
<%@ include file="kaki.jspf" %>
