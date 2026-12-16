<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %><c:set var="judul" value="Nilai peserta"/>
<%@ include file="kepala.jspf" %>
<p class="eyebrow">Dosen</p>
<h1>Nilai peserta</h1>
<section class="panel">
  <h2>Mata kuliah yang diampu</h2>
  <c:if test="${empty daftarMK}"><p>Belum ada mata kuliah yang ditetapkan.</p>
  </c:if>
  <ul>
  <c:forEach var="m" items="${daftarMK}"><li><c:out value="${m.kode()}"/> · <c:out value="${m.nama()}"/> (${m.sks()} SKS)</li>
  </c:forEach></ul>
</section>
<section class="panel">
  <h2>Peserta terdaftar</h2>
  <c:choose>
    <c:when test="${empty peserta}"><p>Belum ada mahasiswa yang mengambil mata kuliah Anda.</p>
    </c:when>
    <c:otherwise>
      <div class="scroll">
        <table>
          <thead>
            <tr><th>Mahasiswa</th><th>Mata kuliah</th><th>Semester</th><th>Nilai 0–100</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach items="${peserta}" var="n">
              <tr><td><c:out value="${n.mahasiswa()}"/><br><small><c:out value="${n.nim()}"/></small></td><td><c:out value="${n.mataKuliah()}"/></td><td><c:out value="${n.semester()}"/></td><td>
                <form method="post" class="inline">
                  <%@ include file="token.jspf" %>
                  <input type="hidden" name="krsId" value="${n.krsId()}"><input type="hidden" name="kode" value="${fn:escapeXml(n.kode())}"><input name="angka" aria-label="Nilai untuk ${fn:escapeXml(n.mahasiswa())}" type="number" step="any" min="0" max="100" value="${n.angka()}" required>
                  <button name="aksi" value="${n.angka() eq null ? 'input' : 'koreksi'}">${n.angka() eq null ? 'Simpan' : 'Koreksi'}</button>
                </form></td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </c:otherwise>
  </c:choose>
</section>
<%@ include file="kaki.jspf" %>
