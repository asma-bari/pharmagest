let auth = null;
let medicaments = [];
let panier = [];
let idEnEdition = null;

const $ = id => document.getElementById(id);

function echapper(texte) {
  return String(texte ?? '').replace(/[&<>"']/g, c =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

function formaterDate(d) {
  return d ? new Date(d).toLocaleString('fr-FR') : '';
}

function formaterDateCourte(d) {
  return d ? new Date(d + 'T00:00:00').toLocaleDateString('fr-FR') : '';
}

function formaterPrix(n) {
  return Number(n || 0).toLocaleString('fr-FR', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + ' DH';
}

function afficherMessage(texte, erreur = false) {
  const m = $('message');
  m.textContent = texte;
  m.className = erreur ? 'erreur' : 'succes';
  setTimeout(() => m.className = 'cache', 3500);
}

function joursAvantPeremption(date) {
  if (!date) return null;
  const aujourdhui = new Date(new Date().toDateString());
  return Math.round((new Date(date + 'T00:00:00') - aujourdhui) / 86400000);
}

function statutDe(m) {
  const jours = joursAvantPeremption(m.datePeremption);
  if (jours !== null && jours < 0) return 'PERIME';
  if (m.quantiteStock === 0) return 'RUPTURE';
  if (m.quantiteStock <= m.seuilAlerte) return 'FAIBLE';
  return 'OK';
}
const LIBELLES = { OK: 'Normal', FAIBLE: 'Stock faible', RUPTURE: 'Rupture', PERIME: 'Périmé' };

async function api(methode, url, corps) {
  const options = { method: methode, headers: { Authorization: auth } };
  if (corps !== undefined) {
    options.headers['Content-Type'] = 'application/json';
    options.body = JSON.stringify(corps);
  }
  const reponse = await fetch(url, options);

  if (!reponse.ok) {
    let message = 'Erreur ' + reponse.status;
    if (reponse.status === 403) {
      message = "Action réservée à l'administrateur";
    } else {
      try { message = (await reponse.json()).message || message; } catch (e) { }
    }
    const erreur = new Error(message);
    erreur.status = reponse.status;
    throw erreur;
  }
  return reponse.status === 204 ? null : reponse.json();
}

async function executer(action) {
  try {
    await action();
  } catch (e) {
    if (e.status === 401) { deconnexion(); }
    afficherMessage(e.message, true);
  }
}

$('form-connexion').addEventListener('submit', async e => {
  e.preventDefault();
  const texte = $('login').value + ':' + $('motdepasse').value;
  auth = 'Basic ' + btoa(String.fromCharCode(...new TextEncoder().encode(texte)));
  try {
    const moi = await api('GET', '/api/auth/me');
    const estAdmin = moi.roles.includes('ROLE_ADMIN');
    document.body.classList.toggle('est-admin', estAdmin);
    $('nom-utilisateur').textContent = moi.username + (estAdmin ? ' (administrateur)' : ' (pharmacien)') + ' ';
    $('connexion').classList.add('cache');
    $('application').classList.remove('cache');
    $('utilisateur').classList.remove('cache');
    await executer(chargerTout);
  } catch (err) {
    auth = null;
    afficherMessage('Identifiant ou mot de passe incorrect', true);
  }
});

function deconnexion() {
  auth = null;
  panier = [];
  $('application').classList.add('cache');
  $('utilisateur').classList.add('cache');
  $('connexion').classList.remove('cache');
}
$('btn-deconnexion').addEventListener('click', deconnexion);

document.querySelectorAll('.onglet').forEach(bouton => {
  bouton.addEventListener('click', () => {
    document.querySelectorAll('.onglet').forEach(b => b.classList.toggle('actif', b === bouton));
    document.querySelectorAll('.page').forEach(p =>
      p.classList.toggle('cache', p.id !== 'page-' + bouton.dataset.page));
    executer(chargerTout);
  });
});

async function chargerTout() {
  await chargerMedicaments();
  await Promise.all([chargerAccueil(), chargerStock(), chargerVentes(), chargerAlertes()]);
}

async function chargerAccueil() {
  const s = await api('GET', '/api/statistiques');
  const cartes = [
    { valeur: s.nbMedicaments, libelle: 'Médicaments référencés' },
    { valeur: formaterPrix(s.valeurStock), libelle: 'Valeur du stock (' + s.unitesEnStock + ' unités)' },
    { valeur: formaterPrix(s.chiffreAffairesJour), libelle: "Chiffre d'affaires du jour (" + s.nbVentesJour + ' vente(s))' },
    { valeur: s.nbAlertesStock, libelle: 'Alertes de stock', rouge: s.nbAlertesStock > 0 },
    { valeur: s.nbPerimes, libelle: 'Médicaments périmés', rouge: s.nbPerimes > 0 }
  ];
  $('cartes').innerHTML = cartes.map(c => `<div class="carte ${c.rouge ? 'rouge' : ''}">
      <div class="valeur">${echapper(c.valeur)}</div><div class="libelle">${echapper(c.libelle)}</div></div>`).join('');

  const maximum = Math.max(1, ...s.ventes7Jours.map(j => Number(j.montant)));
  $('barres').innerHTML = s.ventes7Jours.map(j => {
    const jour = new Date(j.date + 'T00:00:00').toLocaleDateString('fr-FR', { weekday: 'short', day: '2-digit', month: '2-digit' });
    const largeur = Math.round(Number(j.montant) / maximum * 100);
    return `<div class="barre-ligne"><span>${jour}</span>
      <div class="barre-fond"><div class="barre" style="width:${largeur}%"></div></div>
      <span class="barre-valeur">${formaterPrix(j.montant)}</span></div>`;
  }).join('');
}

async function chargerMedicaments() {
  medicaments = await api('GET', '/api/medicaments');
  remplirCategories();
  afficherMedicaments();
  remplirListesDeroulantes();
}

function remplirCategories() {
  const select = $('filtre-categorie');
  const choix = select.value;
  const categories = [...new Set(medicaments.map(m => m.categorie).filter(Boolean))].sort();
  select.innerHTML = '<option value="">Toutes les catégories</option>' +
    categories.map(c => `<option>${echapper(c)}</option>`).join('');
  select.value = categories.includes(choix) ? choix : '';
}

function medicamentsFiltres() {
  const recherche = $('recherche').value.trim().toLowerCase();
  const categorie = $('filtre-categorie').value;
  const statut = $('filtre-statut').value;
  return medicaments.filter(m =>
    m.nom.toLowerCase().includes(recherche) &&
    (!categorie || m.categorie === categorie) &&
    (!statut || statutDe(m) === statut));
}

function afficherMedicaments() {
  const liste = medicamentsFiltres();
  $('tbody-medicaments').innerHTML = liste.map(m => {
    const statut = statutDe(m);
    return `<tr>
        <td>${echapper(m.nom)}</td>
        <td>${echapper(m.categorie)}</td>
        <td>${formaterPrix(m.prixUnitaire)}</td>
        <td>${m.quantiteStock}</td>
        <td class="${statut}">${LIBELLES[statut]}</td>
        <td>${formaterDateCourte(m.datePeremption)}</td>
        <td class="admin">
          <button class="petit" data-action="modifier" data-id="${m.id}">Modifier</button>
          <button class="petit danger" data-action="supprimer" data-id="${m.id}">Supprimer</button>
        </td>
      </tr>`;
  }).join('') || '<tr><td colspan="7">Aucun médicament</td></tr>';
  $('compteur-medicaments').textContent = liste.length + ' médicament(s) affiché(s) sur ' + medicaments.length;
}
['recherche', 'filtre-categorie', 'filtre-statut'].forEach(id => {
  $(id).addEventListener('input', afficherMedicaments);
});

$('btn-export').addEventListener('click', () => {
  const lignes = [['Nom', 'Catégorie', 'Prix (DH)', 'Stock', 'Seuil', 'Péremption', 'Statut']];
  medicamentsFiltres().forEach(m => lignes.push([
    m.nom, m.categorie, m.prixUnitaire, m.quantiteStock, m.seuilAlerte, m.datePeremption, LIBELLES[statutDe(m)]]));
  const csv = '\ufeff' + lignes.map(l => l.map(c => '"' + String(c ?? '').replace(/"/g, '""') + '"').join(';')).join('\r\n');
  const lien = document.createElement('a');
  lien.href = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }));
  lien.download = 'medicaments.csv';
  lien.click();
});

function remplirListesDeroulantes() {
  const options = medicaments
    .map(m => `<option value="${m.id}">${echapper(m.nom)} (stock : ${m.quantiteStock})</option>`)
    .join('');
  ['appro-medicament', 'ajust-medicament', 'vente-medicament'].forEach(id => {
    const choix = $(id).value;
    $(id).innerHTML = options;
    if (choix) $(id).value = choix;
  });
}

function reinitialiserFormulaire() {
  idEnEdition = null;
  $('form-medicament').reset();
  $('med-seuil').value = 10;
  $('med-stock').value = 0;
  $('med-stock').disabled = false;
  $('titre-formulaire').textContent = 'Ajouter un médicament';
}
$('btn-annuler-med').addEventListener('click', reinitialiserFormulaire);

$('form-medicament').addEventListener('submit', e => {
  e.preventDefault();
  executer(async () => {
    const corps = {
      nom: $('med-nom').value.trim(),
      categorie: $('med-categorie').value.trim(),
      description: $('med-description').value.trim(),
      prixUnitaire: parseFloat($('med-prix').value),
      quantiteStock: parseInt($('med-stock').value || '0', 10),
      seuilAlerte: parseInt($('med-seuil').value || '0', 10),
      datePeremption: $('med-peremption').value || null
    };
    if (idEnEdition) {
      await api('PUT', '/api/medicaments/' + idEnEdition, corps);
    } else {
      await api('POST', '/api/medicaments', corps);
    }
    afficherMessage('Médicament enregistré');
    reinitialiserFormulaire();
    await chargerTout();
  });
});

$('tbody-medicaments').addEventListener('click', e => {
  const bouton = e.target.closest('button');
  if (!bouton) return;
  const id = Number(bouton.dataset.id);
  const m = medicaments.find(x => x.id === id);

  if (bouton.dataset.action === 'modifier') {
    idEnEdition = id;
    $('med-nom').value = m.nom;
    $('med-categorie').value = m.categorie ?? '';
    $('med-description').value = m.description ?? '';
    $('med-prix').value = m.prixUnitaire;
    $('med-stock').value = m.quantiteStock;
    $('med-stock').disabled = true;
    $('med-seuil').value = m.seuilAlerte;
    $('med-peremption').value = m.datePeremption ?? '';
    $('titre-formulaire').textContent = 'Modifier : ' + m.nom;
    window.scrollTo(0, 0);
  }

  if (bouton.dataset.action === 'supprimer' && confirm('Supprimer « ' + m.nom + ' » ?')) {
    executer(async () => {
      await api('DELETE', '/api/medicaments/' + id);
      afficherMessage('Médicament supprimé');
      await chargerTout();
    });
  }
});

const NIVEAUX = { OK: 'Normal', FAIBLE: 'Stock faible', RUPTURE: 'Rupture' };
const TYPES = { ENTREE: 'Entrée', SORTIE: 'Sortie', AJUSTEMENT: 'Ajustement' };
let stockComplet = [];

async function chargerStock() {
  stockComplet = await api('GET', '/api/stock');
  afficherStock();

  const mouvements = await api('GET', '/api/stock/mouvements');
  $('tbody-mouvements').innerHTML = mouvements.slice(0, 20).map(m => `<tr>
      <td>${formaterDate(m.dateMouvement)}</td><td>${echapper(m.medicamentNom)}</td>
      <td>${TYPES[m.type]}</td><td>${m.quantite}</td><td>${echapper(m.motif)}</td></tr>`).join('');
}

function afficherStock() {
  const recherche = $('recherche-stock').value.trim().toLowerCase();
  $('tbody-stock').innerHTML = stockComplet
    .filter(s => s.nom.toLowerCase().includes(recherche))
    .map(s => `<tr>
      <td>${echapper(s.nom)}</td><td>${s.quantiteStock}</td><td>${s.seuilAlerte}</td>
      <td class="${s.niveau}">${NIVEAUX[s.niveau]}</td></tr>`).join('');
}
$('recherche-stock').addEventListener('input', afficherStock);

$('form-appro').addEventListener('submit', e => {
  e.preventDefault();
  executer(async () => {
    await api('POST', '/api/stock/approvisionnement', {
      medicamentId: Number($('appro-medicament').value),
      quantite: parseInt($('appro-quantite').value, 10),
      motif: $('appro-motif').value
    });
    afficherMessage('Stock mis à jour');
    $('form-appro').reset();
    await chargerTout();
  });
});

$('form-ajust').addEventListener('submit', e => {
  e.preventDefault();
  executer(async () => {
    await api('POST', '/api/stock/ajustement', {
      medicamentId: Number($('ajust-medicament').value),
      nouvelleQuantite: parseInt($('ajust-quantite').value, 10),
      motif: $('ajust-motif').value
    });
    afficherMessage('Inventaire ajusté');
    $('form-ajust').reset();
    await chargerTout();
  });
});

function afficherPanier() {
  let total = 0;
  $('tbody-panier').innerHTML = panier.map((l, i) => {
    total += l.prix * l.quantite;
    return `<tr><td>${echapper(l.nom)}</td><td>${l.quantite}</td>
      <td>${formaterPrix(l.prix)}</td><td>${formaterPrix(l.prix * l.quantite)}</td>
      <td><button class="petit danger" data-index="${i}">Retirer</button></td></tr>`;
  }).join('') || '<tr><td colspan="5">Panier vide</td></tr>';
  $('total-panier').textContent = total.toFixed(2);
}

$('form-vente').addEventListener('submit', e => {
  e.preventDefault();
  const id = Number($('vente-medicament').value);
  const quantite = parseInt($('vente-quantite').value, 10);
  const m = medicaments.find(x => x.id === id);
  if (!m) return;
  const ligne = panier.find(l => l.id === id);
  if (ligne) { ligne.quantite += quantite; }
  else { panier.push({ id: id, nom: m.nom, prix: m.prixUnitaire, quantite: quantite }); }
  afficherPanier();
});

$('tbody-panier').addEventListener('click', e => {
  const bouton = e.target.closest('button');
  if (bouton) { panier.splice(Number(bouton.dataset.index), 1); afficherPanier(); }
});

$('btn-valider-vente').addEventListener('click', () => {
  if (panier.length === 0) { afficherMessage('Le panier est vide', true); return; }
  executer(async () => {
    const vente = await api('POST', '/api/ventes', {
      lignes: panier.map(l => ({ medicamentId: l.id, quantite: l.quantite }))
    });
    afficherMessage('Vente n° ' + vente.id + ' enregistrée : ' + formaterPrix(vente.montantTotal));
    panier = [];
    afficherPanier();
    await chargerTout();
  });
});

async function chargerVentes() {
  const ventes = await api('GET', '/api/ventes');
  $('tbody-ventes').innerHTML = ventes.map(v => `<tr>
      <td>${v.id}</td><td>${formaterDate(v.dateVente)}</td>
      <td>${v.lignes.map(l => echapper(l.medicamentNom) + ' x ' + l.quantite).join('<br>')}</td>
      <td>${formaterPrix(v.montantTotal)}</td>
      <td class="${v.statut}">${v.statut === 'VALIDEE' ? 'Validée' : 'Annulée'}</td>
      <td>${v.statut === 'VALIDEE'
          ? `<button class="petit danger" data-id="${v.id}">Annuler</button>` : ''}</td></tr>`).join('')
    || '<tr><td colspan="6">Aucune vente</td></tr>';
}

$('tbody-ventes').addEventListener('click', e => {
  const bouton = e.target.closest('button');
  if (!bouton || !confirm('Annuler cette vente ? Le stock sera restauré.')) return;
  executer(async () => {
    await api('POST', '/api/ventes/' + bouton.dataset.id + '/annuler');
    afficherMessage('Vente annulée');
    await chargerTout();
  });
});

async function chargerAlertes() {
  const faibles = await api('GET', '/api/alertes/stock-faible');
  $('tbody-alertes-stock').innerHTML = faibles.map(s => `<tr>
      <td>${echapper(s.nom)}</td><td>${s.quantiteStock}</td><td>${s.seuilAlerte}</td>
      <td class="${s.niveau}">${NIVEAUX[s.niveau]}</td></tr>`).join('')
    || '<tr><td colspan="4">Aucune alerte de stock</td></tr>';

  const perimes = await api('GET', '/api/alertes/peremption?jours=30');
  $('tbody-alertes-peremption').innerHTML = perimes.map(m => {
    const jours = joursAvantPeremption(m.datePeremption);
    const etat = jours < 0 ? `<span class="PERIME">Périmé depuis ${-jours} j</span>`
                           : `<span class="FAIBLE">Expire dans ${jours} j</span>`;
    return `<tr><td>${echapper(m.nom)}</td><td>${m.quantiteStock}</td>
      <td>${formaterDateCourte(m.datePeremption)}</td><td>${etat}</td></tr>`;
  }).join('') || '<tr><td colspan="4">Aucune péremption proche</td></tr>';
}

afficherPanier();
